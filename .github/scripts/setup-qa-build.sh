#!/usr/bin/env bash
# Run once by the project owner in Google Cloud Shell, never in CI:
#   bash .github/scripts/setup-qa-build.sh <project-id> <tester email> [more emails]
# Lets the `test-` tags of this repo send test builds to Firebase App Distribution
# without a key, and invites the testers. Safe to run again, also to add testers.
set -euo pipefail

PROJECT="${1:?Usage: setup-qa-build.sh <project-id> <tester email> [more emails]}"
shift
REPOSITORY_ID=1144402085 # AxmedStark/PekSeries, stays the same after a rename
# Not the pool of the Firebase deploy: every login from a pool counts as the same
# repo there, so a tag could then deploy the push job without an approval.
POOL=github-qa
PROVIDER=pekseries
ACCOUNT="qa-builds@$PROJECT.iam.gserviceaccount.com"
NUMBER="$(gcloud projects describe "$PROJECT" --format='value(projectNumber)')"

gcloud services enable firebaseappdistribution.googleapis.com iamcredentials.googleapis.com sts.googleapis.com \
  --project "$PROJECT"

gcloud iam service-accounts describe "$ACCOUNT" --project "$PROJECT" > /dev/null 2>&1 || {
  gcloud iam service-accounts create qa-builds --project "$PROJECT" --display-name 'QA builds from GitHub'
  sleep 15 # a new account is not visible to the commands below right away
}

# Test builds and testers only. This account can change nothing else.
gcloud projects add-iam-policy-binding "$PROJECT" --member "serviceAccount:$ACCOUNT" \
  --role roles/firebaseappdistro.admin --condition None --quiet > /dev/null

gcloud iam workload-identity-pools describe "$POOL" --project "$PROJECT" --location global > /dev/null 2>&1 ||
  gcloud iam workload-identity-pools create "$POOL" --project "$PROJECT" --location global --display-name 'GitHub QA builds'

gcloud iam workload-identity-pools providers describe "$PROVIDER" --project "$PROJECT" --location global \
  --workload-identity-pool "$POOL" > /dev/null 2>&1 ||
  gcloud iam workload-identity-pools providers create-oidc "$PROVIDER" --project "$PROJECT" --location global \
    --workload-identity-pool "$POOL" --issuer-uri https://token.actions.githubusercontent.com \
    --attribute-mapping 'google.subject=assertion.sub,attribute.repository_id=assertion.repository_id' \
    --attribute-condition "assertion.repository_id == '$REPOSITORY_ID' && assertion.environment == 'qa' && assertion.ref.startsWith('refs/tags/test-')"

gcloud iam service-accounts add-iam-policy-binding "$ACCOUNT" --project "$PROJECT" \
  --role roles/iam.workloadIdentityUser --quiet > /dev/null \
  --member "principalSet://iam.googleapis.com/projects/$NUMBER/locations/global/workloadIdentityPools/$POOL/attribute.repository_id/$REPOSITORY_ID"

# Fails when the group is already there, which is fine.
firebase appdistribution:group:create QA qa --project "$PROJECT" || true
if [ "$#" -gt 0 ]; then
  firebase appdistribution:testers:add "$@" --group-alias qa --project "$PROJECT"
fi

echo
echo 'Add these under Settings > Environments > qa > Environment variables:'
echo "GCP_WORKLOAD_IDENTITY_PROVIDER = projects/$NUMBER/locations/global/workloadIdentityPools/$POOL/providers/$PROVIDER"
echo "GCP_QA_SERVICE_ACCOUNT = $ACCOUNT"

# ============================================================================
# :core:network — consumer R8 rules
# ============================================================================

# --- Wire DTOs ---------------------------------------------------------------
# Gson matches TMDB and TVMaze responses by field name (poster_path, airstamp,
# external_ids ...). Renaming any of them makes Gson return an object with every
# field null.
-keep class az.pekstudios.pekseries.core.network.remote.** {
    <init>(...);
    <fields>;
    <methods>;
}

# --- Retrofit ----------------------------------------------------------------
# Service interfaces are implemented by a runtime proxy, so the interface, its
# annotations and its generic signatures must all survive.
-keep,allowobfuscation interface az.pekstudios.pekseries.core.network.remote.TmdbApi
-keep,allowobfuscation interface az.pekstudios.pekseries.core.network.remote.TvMazeApi

# The general rules for Retrofit and Gson are in :platform:network.

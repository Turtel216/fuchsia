package app.fuchsia.identity.api;

/**
 * Whether first-run setup is still to be done.
 *
 * @param required whether the install still needs its owner account, so the web app must show the setup wizard
 */
record SetupStatusResponse(boolean required) {}

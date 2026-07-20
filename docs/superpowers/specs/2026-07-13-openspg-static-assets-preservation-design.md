# OpenSPG Frontend Static Assets Preservation Design

## Goal

Preserve the complete frontend bundle from the original OpenSPG container in the local source tree so every Maven service build contains the web UI.

## Source Of Truth

- Container backup: `/arks-sofaboot-0.0.1-SNAPSHOT-executable.jar.bak-20260713141125`
- Archive prefix: `BOOT-INF/classes/static/`
- Expected files: `291`
- Expected uncompressed bytes: `31,519,296`
- Expected `index.html` bytes: `6,239`
- Expected `index.html` SHA-256: `8a761d476b346e27f7caac5aef78f5c5895007efc2937521f41a8f7456812269`

## Design

Extract only the contents below `BOOT-INF/classes/static/` into
`server/arks/sofaboot/src/main/resources/static/`. Spring Boot's standard Maven resource processing will copy this directory to `BOOT-INF/classes/static/` in the executable Jar. No deployment-time dependency on an old Jar is required after extraction.

The existing container startup patch may overwrite `074e2787-async.bc0f3ce0.js`; this is intentional and must not remove any other static resource.

## Runtime Compatibility

The container image includes 12 `com.antgroup.openspgapp-*` modules that implement the web UI's `/v1/accounts`, `/v1/projects`, permission, and configuration APIs. These modules are not produced by the local open-source Maven reactor. Replacing the complete container Jar with the local executable Jar therefore renders the files but breaks the UI with HTTP 404 responses.

Use `dev/release/server/overlay_kb_retrieval.py` to overlay only the retrieval DTO, controller, manager, and Pemja classes onto the original complete container runtime. The tool rejects a base Jar unless it has exactly 291 static files, 31,519,296 uncompressed static bytes, the expected index hash, and 12 openspgapp modules. It preserves those inventories byte-for-byte and changes only four nested OpenSPG module Jars.

## Deployment

1. Verify the source directory is initially missing `static/index.html`.
2. Copy the original backup Jar to a temporary host path.
3. Extract the static subtree and copy it into the source resource directory.
4. Verify exact file count, byte count, and index hash against the source-of-truth inventory.
5. Build the executable Jar and verify the same inventory under `BOOT-INF/classes/static/`.
6. Run the overlay tool against the original complete container Jar and verify it retains 291 static files and 12 openspgapp modules.
7. Back up the running container Jar, deploy the overlay output, and restart the service. Do not deploy the local executable Jar directly to this image.

## Verification

- `GET /` returns HTTP 200 and the restored `index.html`.
- Every local script or stylesheet referenced by `index.html` returns HTTP 200 with a non-empty body.
- A browser load reports no failed HTTP responses; an unauthenticated browser reaches the normal login screen.
- The running Jar contains all 291 original static files; only the known startup-patched asset may differ in content.
- The running Jar contains all 12 original openspgapp modules.
- Text, vector, graph, hybrid, and result lookup retrieval endpoints respond successfully with an authenticated OpenSPG session.

## Rollback

Keep the pre-deployment container Jar backup. If deployment verification fails, restore that backup and restart the container before further investigation.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Echo Grafana operator path

This directory contains a Grafana Infinity datasource and dashboard candidate for the intended path:

```text
Grafana OAuth passthrough → Echo Retrieval PEP → Themis → authorized Logging events
```

The upstream [Infinity datasource configuration guide](https://grafana.com/docs/plugins/yesoreyeram-infinity-datasource/latest/setup/provisioning)
documents OAuth passthrough, datasource provisioning, and custom headers. Its current plugin documentation requires
Grafana 11.6 or later. The provisioning enables `oauthPassThru`, restricts the configured host, and sends the requested
Role in `X-Harmonia-Requested-Role`; the bearer identity remains the token of the logged-in Grafana user. The Role header
is only a request to Themis and is not an authority claim.

Before enabling this provisioning, the deployment must:

- Install and pin a reviewed `yesoreyeram-infinity-datasource` release compatible with Grafana 11.6 or later.
- Set `HARMONIA_LOGGING_API_URL` to the existing trusted HTTPS ingress origin for Echo Retrieval, without credentials
  or a path, and set `HARMONIA_LOGGING_API_HOST` to that exact origin. The dashboard adds the fixed `/api/v1/logevents`
  path and ISO 8601 time filters as URL parameters; the all-origins panel omits the origin parameter, while the selected-
  origin panel accepts an optional UUIDv4 filter (an empty textbox is treated as omitted).
- Set `HARMONIA_LOGGING_ROLE` to the deployment's Themis-selected Logging operator Role identifier.
- Configure Grafana's OAuth provider so the signed-in operator has a valid OAuth access token available for passthrough.
- Mount `provisioning/` and `dashboards/` using the declared Grafana provisioning paths.

Grafana has no database credentials and the datasource points only to Echo Retrieval; it must never be given direct
access to authoritative Logging tables.

## Current qualification

The dashboard offers one query with no origin filter (all origins in the authorised Role scope) and one query filtered
to the entered origin; an empty origin textbox leaves the Role scope unchanged. Both pass Grafana's selected time range as ISO 8601 instants; Themis remains the source of the
Role scope and the Echo API remains the only data path. This is provisioning/configuration evidence only. A live
Grafana deployment, Grafana OAuth provider, trusted TLS ingress, and live Themis-backed operator session have not been
verified here. The required Grafana/OIDC/secured-JGroups/PostgreSQL-HA integration path therefore remains an
acceptance blocker. Do not treat this configuration or a direct Retrieval API test as proof that Grafana-mediated
retrieval works.
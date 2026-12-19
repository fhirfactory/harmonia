Task-Issued-At: 2026-12-19T08:23:06.513Z

Event source: Codex session 01a28d17-270e-78c2-bd2e-9164958295e7, Solution Architect reply entering the interaction, ["request_user_input_async","call_25a8c54a555c49ffadf10e62c0af8ecc",0]

# Software preservation · prospective Architecture 1.1.45/001

Solution Architect instruction to Codex. Review and proposed amendments only.
The current Architecture is 1.1.43. The pending 1.1.44/001 review is separate.
Origin feature/BL-0015-Kleio-Implementation at 7aa6808758c71f74383a5aed5e46ce344b3ba990.

## Question

Software Development Praxis §§4, 6 and 7 require retention of formally submitted candidates and verification evidence before release. Under AGENTS.md §1.5, how should DR-5’s release preservation boundary apply to those records?

## Issued wording

Request a separate governance review to change pre-release retention requirements.

The intended software preservation boundary is formal release as software-x.x.x, not candidate submission or incremental acceptance.

Initiate a separate, bounded governance review of the Software Development Praxis and associated AGENTS.md provisions to establish this principle.

Pre-release candidate implementations, patches, intermediate verification evidence and superseded engineering artefacts shall not be subject to mandatory historical retention.

Evidence required to substantiate the final software release must be retained against that release.

This does not authorise weakening architectural governance, acceptance criteria, independent verification or Solution Architect authority.

Keep this governance review separate from Architecture 1.1.44/001.

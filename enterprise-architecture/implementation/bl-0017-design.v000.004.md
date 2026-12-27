<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0017 · Paradeigma Mesh Network Test Bed · High-Level Design 000.004

[Backlog Item 000.004](../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.004.md) · [Pending review and production decisions](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md) · [Predecessor 000.003](bl-0017-design.v000.003.md) · [DR-10 verification correction](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-10)

Category C follows [DR-14.01](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14-01) and the [accepted feasibility assessment](bl-0017-category-c-feasibility.v000.001.md) subject to qualifications 13–15. Integrated verification remains outstanding.

**Proposed for Solution Architect review.** The design identifies the actors, the intended exchanges and where their effects can be observed. It grants no runtime permissions. All catalogue identifiers are local to this design. They add no Continuum elements or production Topics.

## 1. System context and ownership

An operator needs to distinguish loss of a Bridge resource from loss of a route, failure of a function and loss of the ability to observe it. The test bed therefore places autonomous workload at the ends of the real Mesh and keeps control and collection available outside that Mesh.

```mermaid
flowchart LR
  O[Operator] -->|deployment, workload, scenario| C[External Conductor C]
  C -->|host CLI| H[Docker and Compose]
  H -->|provision| S
  subgraph S[Reference deployment]
    A[Participant drivers and listeners] <-->|local API| M[Mechane Mesh endpoints and Bridge services]
    T[Management adapters]
  end
  C <-->|Test Management Network| T
  A -->|functional| E[Persistent run files]
  M -->|passive framework observations| E
  H -->|external state| C
  C -->|external observations| E
  E -->|read only| R[Offline analysis in C]
  R --> O
```

**Test bed.** Paradeigma supplies the drivers, listeners, deployment renderer, management adapters, independent observers and offline analysis. Common contracts describe the topology and evidence across languages. C is a standalone host Java CLI with no Mesh dependency. Docker and persistent storage are external resources. No additional broker, database or monitoring service participates.

**System under observation.** The deployment embeds real Mechane code in the participant and Bridge processes. Mechane owns transport, admission, discovery, membership, routing, Heartbeat and operational assessment. A participant calls its local framework and receives through owned listeners. Only the framework can carry the functional exchange. The Bridge subclass adds secured management control only. No simulation flag, reverse dependency, clinical workload or production modification is part of the design.

[Architecture 1.1.50](../design/register/1.1.50/hcrl-1.1.50-001.complete.md), [Foundation](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation) and [Themis](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement) govern component responsibilities. Under the [axioms](../governance/architectural-axioms.md), AX-04 and AX-18 leave recovery and domain authority with their owners. AX-07 requires policy enforcement at each governed action. AX-08, AX-14 and AX-15 require independent observations and explicit uncertainty. AX-10 motivates management through Mesh loss. AX-17 keeps intended but unavailable capabilities visible below.

## 2. SubsystemList and composition

| Key | Logical subsystem |
| --- | --- |
| J1 | Paradeigma.MeshTest.JVM.Subsystem-One |
| J2 | Paradeigma.MeshTest.JVM.Subsystem-Two |
| J3 | Paradeigma.MeshTest.JVM.Subsystem-Three |
| J4 | Paradeigma.MeshTest.JVM.Subsystem-Four |
| J5 | Paradeigma.MeshTest.JVM.Subsystem-Five |
| J6 | Paradeigma.MeshTest.JVM.Subsystem-Six |
| J7 | Paradeigma.MeshTest.JVM.Subsystem-Seven |
| J8 | Paradeigma.MeshTest.JVM.Subsystem-Eight |
| P1 | Paradeigma.MeshTest.Python.Subsystem-One |
| P2 | Paradeigma.MeshTest.Python.Subsystem-Two |
| B1 | Paradeigma.MeshTest.JVM.MeshBridge-One |
| B2 | Paradeigma.MeshTest.JVM.MeshBridge-Two |
| B3 | Paradeigma.MeshTest.JVM.MeshBridge-Three |
| C | Paradeigma.MeshTest.JVM.Conductor |

| Keys | Containment and responsibility |
| --- | --- |
| J1–J8 | Each container hosts one ProcessingPlant inheritor in one CDI context. Its single MeshNode Workshop uses the production controller and six qualified MeshNodeEndpoint ports. A local driver submits work and credential-owned listeners handle incoming functions. |
| P1–P2 | Each container hosts a native Python mechane_mesh.Participant with six configured asyncio endpoints, local workload and owner-bound callbacks. No Java facade. |
| B1–B3 | Each container hosts one MeshBridge inheritor with the production Workshop, controller, plant admission producer and six sets of endpoint, MeshRepeater and MeshWebSocketGateway. The Bridge carries traffic without becoming a synthetic function target. |
| C | The host process owns input validation, rendering, run control, external observation, collection and reporting. It has no Mesh Node, membership, forwarding or endpoint directory role. |

A logical key survives replacement. Bind its configured Role Topics and credential references separately from process boot, endpoint Instance, connection generation and address. DR-9 distinguishes each reference subsystem by Concept and Role Topics. Resolve its current endpoint Instance by domain and Role. Each JVM plant owns its typed configuration tree, one ThemisAgent and one KleioAgent. Component enforcement retains its own identity and context. Startup, registration, admission, shutdown and replacement follow production lifecycle. A restarted process creates fresh actors.

The declared deployment drives generated Compose services and isolated networks. For J JVM participants, P Python participants and B Bridges, provision J + P + B containers, six endpoints each, 6B routers and 6B WSS listeners. Respect production constraints including the inherited three-Bridge minimum. The reference has 13 containers. Other deployments supply their own stable keys and directed relationships without renumbering this reference. No fixed population, all-pairs traffic requirement or scheduling policy is imposed on the renderer.

## 3. NodeList and Mesh Cluster view

Each cell below is one Node. Expand `J1.AU` as `Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-Audit`. In general replace the owner key by its SubsystemList identity and append `.Mesh.Node-` plus the exact domain. A JVM Node denotes a qualified endpoint within the single Workshop. A Python Node denotes the corresponding native Python endpoint.

| Domain key | Domain | Logical Mesh Cluster |
| --- | --- | --- |
| AU | Audit | Paradeigma.MeshTest.Mesh.Cluster-Audit |
| AZ | Authorisation | Paradeigma.MeshTest.Mesh.Cluster-Authorisation |
| LG | Logging | Paradeigma.MeshTest.Mesh.Cluster-Logging |
| MT | ControlPlaneMetrics | Paradeigma.MeshTest.Mesh.Cluster-ControlPlaneMetrics |
| CF | ControlPlaneConfiguration | Paradeigma.MeshTest.Mesh.Cluster-ControlPlaneConfiguration |
| RM | UserSpaceRMI | Paradeigma.MeshTest.Mesh.Cluster-UserSpaceRMI |

| Owner | AU | AZ | LG | MT | CF | RM | Participation |
| --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | J1.AU | J1.AZ | J1.LG | J1.MT | J1.CF | J1.RM | Native |
| J2 | J2.AU | J2.AZ | J2.LG | J2.MT | J2.CF | J2.RM | Native |
| J3 | J3.AU | J3.AZ | J3.LG | J3.MT | J3.CF | J3.RM | Native |
| J4 | J4.AU | J4.AZ | J4.LG | J4.MT | J4.CF | J4.RM | Native |
| J5 | J5.AU | J5.AZ | J5.LG | J5.MT | J5.CF | J5.RM | Native |
| J6 | J6.AU | J6.AZ | J6.LG | J6.MT | J6.CF | J6.RM | Native |
| J7 | J7.AU | J7.AZ | J7.LG | J7.MT | J7.CF | J7.RM | Native |
| J8 | J8.AU | J8.AZ | J8.LG | J8.MT | J8.CF | J8.RM | Native |
| P1 | P1.AU | P1.AZ | P1.LG | P1.MT | P1.CF | P1.RM | Bridged |
| P2 | P2.AU | P2.AZ | P2.LG | P2.MT | P2.CF | P2.RM | Bridged |
| B1 | B1.AU | B1.AZ | B1.LG | B1.MT | B1.CF | B1.RM | Native |
| B2 | B2.AU | B2.AZ | B2.LG | B2.MT | B2.CF | B2.RM | Native |
| B3 | B3.AU | B3.AZ | B3.LG | B3.MT | B3.CF | B3.RM | Native |

Each column defines one isolated communications domain. In each Cluster the intended native JGroups view comprises J1–J8 and B1–B3 in that column (11 members). P1 and P2 participate through WSS and bridged claims, outside the native view. Across the deployment this gives 66 native and 12 bridged Nodes. Configured membership, current ordered views, connected clients and eligible destinations are distinct facts. No cross-domain route exists.

### Bridge resources

Each entry names a Repeater and Gateway alongside its Node. Expand B1.R.AU and B1.G.AU with the same owner and domain substitution using `.Mesh.Repeater-` and `.Mesh.WebSocketGateway-`. Each Repeater owns exactly one resource identified by appending `.GossipRouter`. Each Gateway owns a WSS listener. Neither resource adds a Cluster member.

| Cluster key | B1 · Node / Repeater / Gateway | B2 · Node / Repeater / Gateway | B3 · Node / Repeater / Gateway |
| --- | --- | --- | --- |
| AU | B1.AU / B1.R.AU / B1.G.AU | B2.AU / B2.R.AU / B2.G.AU | B3.AU / B3.R.AU / B3.G.AU |
| AZ | B1.AZ / B1.R.AZ / B1.G.AZ | B2.AZ / B2.R.AZ / B2.G.AZ | B3.AZ / B3.R.AZ / B3.G.AZ |
| LG | B1.LG / B1.R.LG / B1.G.LG | B2.LG / B2.R.LG / B2.G.LG | B3.LG / B3.R.LG / B3.G.LG |
| MT | B1.MT / B1.R.MT / B1.G.MT | B2.MT / B2.R.MT / B2.G.MT | B3.MT / B3.R.MT / B3.G.MT |
| CF | B1.CF / B1.R.CF / B1.G.CF | B2.CF / B2.R.CF / B2.G.CF | B3.CF / B3.R.CF / B3.G.CF |
| RM | B1.RM / B1.R.RM / B1.G.RM | B2.RM / B2.R.RM / B2.G.RM | B3.RM / B3.R.RM / B3.G.RM |

## 4. Reference deployment and communication paths

Read d as one column above, b as one Bridge and i as one participant. Repeat independently in every domain. The diagram shows possible transport paths. It does not require simultaneous connections to every Gateway.

```mermaid
flowchart LR
  J["Ji.d"] <-->|TLS tunnel| R["B1.R.d, B2.R.d, B3.R.d"]
  R <-->|TLS tunnel| B["Bb.d"]
  B <-->|local forwarding adapter| G["Bb.G.d"]
  G <-->|authenticated WSS| P["Pi.d"]
  K["Other JVM Node in d"] <-->|TLS tunnel| R
```

| Relationship family | Directed information and responsibility |
| --- | --- |
| Link.Native(n,b,d) | Every native Node n.d connects and registers with each configured Bb.R.d router in d. Routers carry native traffic back to registered channels. All three are provisioned per column. No particular router is implicit in an Interaction. |
| Link.Access(i,b,d) | Pi.d can connect to each Bb.G.d in preference order, retaining one active crossing per endpoint. The Gateway authenticates the client and binds the crossing to Bb.d. Loss can change the crossing. |
| Link.Cross(b,d) | Bb.G.d forwards authorised traffic to an eligible destination in d. DR-8 includes native destinations via Bb.d and bridged destinations via current crossings, preferring local forwarding on a shared Bridge. Bb.d forwards traffic for the attached Python Instance through Bb.G.d. These are separate directions with current association checks. |
| Link.Discovery(n,d) | Native endpoints advertise claims into their Cluster, including authorised bridged associations where applicable. Receiving Nodes evaluate current membership, identity, leases and eligibility locally. Framework Heartbeat challenge and reply concern wellbeing, separate from transport keepalives and functional work. |

## 5. InteractionList

**Proposed reference coverage.** Every distinct pair of workload participants can be addressed in each domain in both directions as a design objective. This symmetric selection makes every participant both an origin and a destination and exposes asymmetric reachability. It grants no entitlement. The matrix names logical flows independently of runtime routes, workload selection and production feasibility.

Each numbered cell is the suffix of `Interaction.` with the printed digits. Row is source, column is destination. Apply the section's domain key to both. A dash excludes a self-call. Thus `Interaction.01 = Paradeigma.MeshTest.Interaction[J1.AU, J2.AU]` and `Interaction.10` independently originates at J2.AU for J1.AU. Neither represents the other's return leg.

### AU · Audit

| From ↓ / To → | J1 | J2 | J3 | J4 | J5 | J6 | J7 | J8 | P1 | P2 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | — | 01 | 02 | 03 | 04 | 05 | 06 | 07 | 08 | 09 |
| J2 | 10 | — | 11 | 12 | 13 | 14 | 15 | 16 | 17 | 18 |
| J3 | 19 | 20 | — | 21 | 22 | 23 | 24 | 25 | 26 | 27 |
| J4 | 28 | 29 | 30 | — | 31 | 32 | 33 | 34 | 35 | 36 |
| J5 | 37 | 38 | 39 | 40 | — | 41 | 42 | 43 | 44 | 45 |
| J6 | 46 | 47 | 48 | 49 | 50 | — | 51 | 52 | 53 | 54 |
| J7 | 55 | 56 | 57 | 58 | 59 | 60 | — | 61 | 62 | 63 |
| J8 | 64 | 65 | 66 | 67 | 68 | 69 | 70 | — | 71 | 72 |
| P1 | 73 | 74 | 75 | 76 | 77 | 78 | 79 | 80 | — | 81 |
| P2 | 82 | 83 | 84 | 85 | 86 | 87 | 88 | 89 | 90 | — |

### AZ · Authorisation

| From ↓ / To → | J1 | J2 | J3 | J4 | J5 | J6 | J7 | J8 | P1 | P2 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | — | 91 | 92 | 93 | 94 | 95 | 96 | 97 | 98 | 99 |
| J2 | 100 | — | 101 | 102 | 103 | 104 | 105 | 106 | 107 | 108 |
| J3 | 109 | 110 | — | 111 | 112 | 113 | 114 | 115 | 116 | 117 |
| J4 | 118 | 119 | 120 | — | 121 | 122 | 123 | 124 | 125 | 126 |
| J5 | 127 | 128 | 129 | 130 | — | 131 | 132 | 133 | 134 | 135 |
| J6 | 136 | 137 | 138 | 139 | 140 | — | 141 | 142 | 143 | 144 |
| J7 | 145 | 146 | 147 | 148 | 149 | 150 | — | 151 | 152 | 153 |
| J8 | 154 | 155 | 156 | 157 | 158 | 159 | 160 | — | 161 | 162 |
| P1 | 163 | 164 | 165 | 166 | 167 | 168 | 169 | 170 | — | 171 |
| P2 | 172 | 173 | 174 | 175 | 176 | 177 | 178 | 179 | 180 | — |

### LG · Logging

| From ↓ / To → | J1 | J2 | J3 | J4 | J5 | J6 | J7 | J8 | P1 | P2 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | — | 181 | 182 | 183 | 184 | 185 | 186 | 187 | 188 | 189 |
| J2 | 190 | — | 191 | 192 | 193 | 194 | 195 | 196 | 197 | 198 |
| J3 | 199 | 200 | — | 201 | 202 | 203 | 204 | 205 | 206 | 207 |
| J4 | 208 | 209 | 210 | — | 211 | 212 | 213 | 214 | 215 | 216 |
| J5 | 217 | 218 | 219 | 220 | — | 221 | 222 | 223 | 224 | 225 |
| J6 | 226 | 227 | 228 | 229 | 230 | — | 231 | 232 | 233 | 234 |
| J7 | 235 | 236 | 237 | 238 | 239 | 240 | — | 241 | 242 | 243 |
| J8 | 244 | 245 | 246 | 247 | 248 | 249 | 250 | — | 251 | 252 |
| P1 | 253 | 254 | 255 | 256 | 257 | 258 | 259 | 260 | — | 261 |
| P2 | 262 | 263 | 264 | 265 | 266 | 267 | 268 | 269 | 270 | — |

### MT · ControlPlaneMetrics

| From ↓ / To → | J1 | J2 | J3 | J4 | J5 | J6 | J7 | J8 | P1 | P2 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | — | 271 | 272 | 273 | 274 | 275 | 276 | 277 | 278 | 279 |
| J2 | 280 | — | 281 | 282 | 283 | 284 | 285 | 286 | 287 | 288 |
| J3 | 289 | 290 | — | 291 | 292 | 293 | 294 | 295 | 296 | 297 |
| J4 | 298 | 299 | 300 | — | 301 | 302 | 303 | 304 | 305 | 306 |
| J5 | 307 | 308 | 309 | 310 | — | 311 | 312 | 313 | 314 | 315 |
| J6 | 316 | 317 | 318 | 319 | 320 | — | 321 | 322 | 323 | 324 |
| J7 | 325 | 326 | 327 | 328 | 329 | 330 | — | 331 | 332 | 333 |
| J8 | 334 | 335 | 336 | 337 | 338 | 339 | 340 | — | 341 | 342 |
| P1 | 343 | 344 | 345 | 346 | 347 | 348 | 349 | 350 | — | 351 |
| P2 | 352 | 353 | 354 | 355 | 356 | 357 | 358 | 359 | 360 | — |

### CF · ControlPlaneConfiguration

| From ↓ / To → | J1 | J2 | J3 | J4 | J5 | J6 | J7 | J8 | P1 | P2 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | — | 361 | 362 | 363 | 364 | 365 | 366 | 367 | 368 | 369 |
| J2 | 370 | — | 371 | 372 | 373 | 374 | 375 | 376 | 377 | 378 |
| J3 | 379 | 380 | — | 381 | 382 | 383 | 384 | 385 | 386 | 387 |
| J4 | 388 | 389 | 390 | — | 391 | 392 | 393 | 394 | 395 | 396 |
| J5 | 397 | 398 | 399 | 400 | — | 401 | 402 | 403 | 404 | 405 |
| J6 | 406 | 407 | 408 | 409 | 410 | — | 411 | 412 | 413 | 414 |
| J7 | 415 | 416 | 417 | 418 | 419 | 420 | — | 421 | 422 | 423 |
| J8 | 424 | 425 | 426 | 427 | 428 | 429 | 430 | — | 431 | 432 |
| P1 | 433 | 434 | 435 | 436 | 437 | 438 | 439 | 440 | — | 441 |
| P2 | 442 | 443 | 444 | 445 | 446 | 447 | 448 | 449 | 450 | — |

### RM · UserSpaceRMI

| From ↓ / To → | J1 | J2 | J3 | J4 | J5 | J6 | J7 | J8 | P1 | P2 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| J1 | — | 451 | 452 | 453 | 454 | 455 | 456 | 457 | 458 | 459 |
| J2 | 460 | — | 461 | 462 | 463 | 464 | 465 | 466 | 467 | 468 |
| J3 | 469 | 470 | — | 471 | 472 | 473 | 474 | 475 | 476 | 477 |
| J4 | 478 | 479 | 480 | — | 481 | 482 | 483 | 484 | 485 | 486 |
| J5 | 487 | 488 | 489 | 490 | — | 491 | 492 | 493 | 494 | 495 |
| J6 | 496 | 497 | 498 | 499 | 500 | — | 501 | 502 | 503 | 504 |
| J7 | 505 | 506 | 507 | 508 | 509 | 510 | — | 511 | 512 | 513 |
| J8 | 514 | 515 | 516 | 517 | 518 | 519 | 520 | — | 521 | 522 |
| P1 | 523 | 524 | 525 | 526 | 527 | 528 | 529 | 530 | — | 531 |
| P2 | 532 | 533 | 534 | 535 | 536 | 537 | 538 | 539 | 540 | — |

### Function qualification and return paths

Every numbered cell I defines exactly three subjects by suffix. For example, the first cell defines `Interaction.01.RMI`, `Interaction.01.MESSAGE` and `Interaction.01.NOTIFICATION`. The 540 directed relationships yield 1,620 qualified subjects. These are capabilities for review, independent of how many cases or vectors later exercise them.

| Qualification | Exchange from source S to destination D | D to S within the same function |
| --- | --- | --- |
| I.RMI | Request one registered operation at D. D invokes the selected handler. | Correlated functional response or rejection. Successful echo returns the original Test Operation Identifier and independently recomputed checksum. A lost response can leave completion unknown to S. |
| I.MESSAGE | Submit to D for dispatch to all applicable registered listeners. | Each listener validates the Test Operation Identifier and independently recomputes and checks the payload checksum. JVM and Python expose an aggregate Boolean acknowledgement. Positive requires a nonempty listener set and successful handling by all. Missing listeners, rejection or failure preclude success. No echo. |
| I.NOTIFICATION | One-way dispatch to applicable listeners at D. | No functional response or acknowledgement. Local send completion establishes no remote effect. Only independent destination observation can show handling. |

A Test Operation Identifier belongs to a particular invocation of a qualified Interaction. Parcel identity and correlation belong to Mechane. A route change, listener fan-out or late response creates no new architectural Interaction.

| S → D | Per domain | Path in d and applicable dependencies |
| --- | ---: | --- |
| J → J | 56 | S → native Cluster → D via Link.Native. |
| J → P | 16 | S → native Cluster → eligible Bb.d → Bb.G.d → D. Requires a current advertised crossing. |
| P → J | 16 | S → Bb.G.d → Bb.d → native Cluster → D. The DR-9 Python discovery capability remains outstanding. |
| P → P | 2 | S → source crossing → intended same-domain delivery to destination crossing → D. Both shared and distinct Bridge placements remain unsupported under DR-8. DR-9 also applies. No JVM application relay. |

Where applicable a correlated return travels from D back to S through the relevant framework bindings. It does not require a separately initiated reverse operation or guarantee identical physical hops. Production admission and available routing govern both legs.

## 6. Independent management, interruption and restoration

```mermaid
flowchart TB
  C[Conductor C] <-->|Mgmt.Status and Mgmt.Arm| T[Participant and Bridge adapters]
  C -->|Fault.A and Restore.A| X[Bridge management adapter]
  X -.->|resource authority unresolved| R["Bb.R.d.GossipRouter"]
  C -->|Fault.B and Restore.B| H[Host Docker CLI]
  C -->|Fault.C and Restore.C| H
  H -->|Mesh attachment only| M[J1–J8, P1–P2 and B1–B3]
  H --> B["Bb container"]
  H -->|Observe.Host| C
  T -->|Observe.Status| C
```

**Mgmt.Status(s)** connects C to each subject s over a restricted host path to the Test Management Network. Adapters return run, generation, readiness and observation status. **Mgmt.Arm(s)** distributes run-level control to subjects with preconfigured local intent. Participants choose their own submissions. No per-operation commands, route hints or payload transit. **Deploy(s)** connects C through bounded OS child processes to Compose on the host. Docker control remains outside the containers.

**Deployment invariant.** The Mesh Communications Network and Test Management Network remain separate at all times, including startup, normal traffic, every interruption, complete unavailability, intermediate states and restoration. No Mesh communication may use management, including functional traffic, discovery, registration, Heartbeat and recovery. Enforce separation across effective routes and address families, DNS aliases, existing connections, proxies and host forwarding. A surviving management route must never become a fallback Mesh path.

Bind TLS routers, native channels and WSS only on the Mesh network. Bind management only on its own network. Restrict host publication, name resolution and forwarding accordingly. Require separate trust material, authenticated and authorised commands scoped by run, generation, target, operation, expiry and unique command identity. Deny replays, arbitrary commands and unknown authority. Management loss inhibits new faults. External inspection remains available independently of Mesh health. Reconcile uncertain effects before further action and retain unresolved restoration if the required control path is unavailable.

| Relationship | Interruption and restoration ownership | Independent effects |
| --- | --- | --- |
| Fault.A(b,d), Restore.A(b,d) | C requests abrupt loss and return of only Bb.R.d.GossipRouter through the Bridge adapter. DR-7 requires a ParadeigmaMeshRepeater inheritor to exercise protected resource mechanisms directly without HALT, containment or lifecycle transition, failure notification or forced reassessment. The production capability remains outstanding. | The JVM, Repeater lifecycle, five sibling routers and Gateway services remain in place. Observe listener availability and existing client links separately. Orderly stop or simulated partition changes the subject. |
| Fault.B(b), Restore.B(b) | C uses the host runtime to terminate the entire Bb container abruptly and start it again under the same configuration and credentials. Disable automatic restart. | All six sets of Bridge services share the loss. Returning process and component Instances are fresh. Observe survivors separately. |
| Fault.C, Restore.C | In a separate run C uses the host Docker CLI to remove and reattach only the dedicated Mesh network for all thirteen owners. Preserve the same network, container, addresses, aliases and configuration. Never restart subjects. | Processes, runtime identities, autonomous drivers, supervision, management attachments and collection persist. Partial connectivity is a transition. Journal each effect and safely reconcile only owned attachments. |
| Observe.Host(s), Observe.Status(s) | Host runtime supplies external resource and process facts to C. Adapters report their own status independently. | A command result, observed loss, return of service and subsequent distributed recovery are separate facts. |

Paradeigma restores availability only. Mechane detects loss, reports degradation, reconnects, renews claims, rebuilds membership and reassesses state. No forced announcement, affinity adjustment, stale-entry removal, explicit reassessment or application retry by the test bed.

## 7. Test Points and evidence flow

Each Test Point is a named observation location. Bind S and D from the InteractionList, n to an affected Node, b to the actual Bridge, d to the domain and s to a subject. Record the observer and generation separately. These names identify intended visibility even when no sufficient public observer exists.

| Test Point | Observation location and fact | Source |
| --- | --- | --- |
| TP.Intent(S) | Local driver selects work for a qualified Interaction | Participant |
| TP.Submit(S) | Caller hands the operation to its local endpoint | Participant |
| TP.Accept(S) | Framework admits or refuses the submission | Framework |
| TP.Receive(D) | Destination endpoint receives the exchange before listener invocation | Framework |
| TP.Dispatch(D) | Entry to each owned listener, with listener identity | Participant |
| TP.Complete(D) | Listener terminates with its own functional outcome | Participant |
| TP.Return(D) | Framework emits the correlated RMI response or aggregate MESSAGE acknowledgement | Framework |
| TP.Reply(S) | Calling binding receives the response or acknowledgement in its exposed form | Participant |
| TP.Outcome(S) | Caller observes local completion, rejection, exception or wait expiry | Participant |
| TP.Link(n) | Endpoint connections and generation, including Python crossing | Framework |
| TP.View(n) | Native endpoint's ordered membership view | Framework |
| TP.Router(b,d) | Repeater listener and individual router registrations | Framework |
| TP.Gateway(b,d) | Gateway admission, active association and direction of forwarding | Framework |
| TP.Auth(n) | Admission or denial at the enforcing component in the Node path | Framework |
| TP.Route(n,peer) | Local eligibility of the particular peer and current association | Framework |
| TP.Heartbeat(n) | Framework challenge, return or expiry | Framework |
| TP.State(s) | Reported lifecycle and operational assessment of component and aggregate where available | Framework |
| TP.Control(s) | C command intent and management response or loss of reachability | External |
| TP.Loss(target), TP.Restored(target) | Independently observed router service loss and return or container exit and new process. For Category C observe attachment loss and equivalent return per owner and for the whole set, including effective paths | External |
| TP.Resource(s) | Host CPU, memory, process/thread inventory, network and storage I/O, terminal release | External |
| TP.Collect(s) | Collector reads each writer's durable stream and records integrity or gaps | External |

### Trace from each qualified subject

The following bindings apply to **every** numbered cell. A point remains associated if the exchange never reaches it. Record unavailable, unreached and inapplicable separately.

* All three functions bind TP.Intent(S), TP.Submit(S), TP.Accept(S), TP.Receive(D), TP.Dispatch(D), TP.Complete(D) and TP.Outcome(S).
* RMI and MESSAGE additionally bind TP.Return(D) and TP.Reply(S). For NOTIFICATION both are inapplicable. For example, Interaction.01.RMI binds the source points to J1.AU including TP.Reply(J1.AU), and the destination points to J2.AU including TP.Return(J2.AU). Interaction.01.NOTIFICATION retains the same endpoints without those two points.
* For each traversed or intended Link.Native bind TP.Link, TP.View and TP.Router for the relevant native Nodes and routers. For each Link.Access and Link.Cross bind TP.Link at the Python endpoint, TP.Gateway at the crossing and native points at its Bridge Node. Bind TP.Auth, TP.Route and TP.Heartbeat where the corresponding framework decisions occur, separately for each direction. A Python client has no native TP.View. Keep an unobserved crossing unknown.
* Link.Discovery binds TP.View, TP.Route and TP.Heartbeat. Correlate TP.State, TP.Resource and TP.Collect by subject and observation interval. Deploy and Mgmt bind TP.Control and TP.Resource. Each Fault/Restore pair binds TP.Control, TP.Loss and TP.Restored for its target, plus TP.Router and TP.Link for A or all affected Bridge points and TP.Resource for B. For Category C bind TP.Control, TP.Resource and TP.Collect to every owner. Correlate external interface, routing and flow observations with TP.Link, TP.Router, TP.Gateway, TP.View, TP.Route, TP.Heartbeat and TP.State across six domains. TP.Loss for the set requires independent proof of complete isolation. TP.Restored requires original attachment equivalence. Neither command receipts nor silence suffice. Record functional recovery separately. Correlation in time alone does not establish causation.

### Collection and analysis

Participant writers → functional JSONL, passive production observers → framework JSONL and C → external JSONL. Each writes a distinct persistent run stream outside the disposable container layer. C inventories and reads the mounted files independently of the Mesh. Offline analysis joins by run, qualified Interaction and Test Operation Identifier, checking actual peers, domain, boot, ordinal and available Parcel lineage. Infrastructure observations join by resource, generation, domain and bounded time interval. Retain raw observations as the basis for regenerating timelines, resource charts and summaries.

**MESSAGE evidence under DR-10.** Preserve the registered listener set at dispatch, each invocation and validation at TP.Dispatch and TP.Complete, framework aggregate emission at TP.Return, observed correlated receipt at TP.Reply and raw binding outcome at TP.Outcome. Keep distinct request and response Parcel IDs and their correlation when observable. The operation identity comes from intent and receiver evidence. Never manufacture it in the acknowledgement. Missing lineage limits the corresponding claim.

| Observation | Meaning |
| --- | --- |
| Correlated positive aggregate received | Reported success. Confirm actual processing independently for every applicable listener before awarding success. |
| Correlated negative aggregate received | Reported aggregate processing failure. Determine individual effects independently. |
| No acknowledgement received by the observed deadline | Caller has no confirmation by that deadline. Emission or listener completion may still be established separately. |
| Communication failure with incomplete destination evidence | Preserve the failure and unknown remote effect. Retain subsequent evidence without rewriting the caller's original outcome. |

A caller-visible false alone establishes neither a negative acknowledgement nor destination failure. Use independently correlated framework evidence to distinguish outcomes. Missing observation alone leaves receipt unknown. Keep conflicts visible. A communication failure can coexist with non-receipt or independently established processing.

Use UTC with clock uncertainty and local monotonic elapsed time. Preserve committed prefixes and expose truncation, lost sequences, unavailable identifiers and censored intervals. Distinguish fan-out, duplicate delivery and duplicate ingestion. A sender timeout and later destination completion can coexist. Keep reported health, eligibility, observed delivery and evidence completeness independent. Exclude PHI, secrets, payloads and unchecked diagnostics. Test evidence confers no audit authority.

## 8. Production dependencies and engineering handoff

The [pinned source review](bl-0017-design.v000.001.md#production-dependency-review) supplies source locators for the following limits at `e051a959b2cec15e8d470f485c35edee762e8315`. The pending HCRL distinguishes design decisions from unfulfilled execution gates. No runtime capability is inferred.

| DR | Impact on this design |
| --- | --- |
| 7 | Private LimitedRouter ownership and RouterPort lifecycle access leave Fault.A and Restore.A unavailable. No reflection or replacement. |
| 8 | Python native_roles checks Role membership. DomainRoutingTable.nativeDestination excludes bridged destinations. Keep both P → P directions in every column. |
| 9 | Python needs authenticated discovery equivalent to resolveEndpointInstance(domain, role) with distinguished subsystem Roles. C cannot supply discovery. |
| 10 | Paradeigma verification corrected. Preserve the production Boolean contract. Apply §7 to MESSAGE wherever earlier engineering inputs or plan impacts assume an echo. No extra exchange, acknowledgement payload, production API or wire change for verification. |
| 11 | Live plants require supported CDI, configuration, registry, execution, security, metrics, logging and audit providers. Test fixtures confer no exception. |
| 12 | Startup announcement and callable reassessment do not establish autonomous renewal, Heartbeat or recovery. Passive collection cannot drive them. |
| 13 | Counts, listening state and latest samples cannot establish full TP.View, TP.Router registrations, TP.Auth, TP.Route, TP.Accept or per-operation receipt, return and Parcel linkage. Preserve gaps and withhold dependent claims. |

Retain the earlier [three input contracts](bl-0017-design.v000.001.md#three-input-contracts), [generation and identity considerations](bl-0017-design.v000.001.md#work-and-identity), [evidence schema](bl-0017-design.v000.001.md#shared-evidence-contract) and [recovery safeguards](bl-0017-design.v000.001.md#fault-and-recovery-contract) as engineering proposals. Deployment declares topology and trust, workload selects qualified flows and scenario controls run intent. For MESSAGE the DR-10 rules in §§5 and 7 and [Test Plan 000.006](../testing/plans/paradeigma-mesh-test-plan.v000.006.md) replace earlier echo assumptions. See [Implementation Plan 000.002](bl-0017-implementation-plan.v000.002.md).

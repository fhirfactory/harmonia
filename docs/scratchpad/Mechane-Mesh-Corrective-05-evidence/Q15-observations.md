# Q15 observations during Corrective 05 regression

These are incidental observations of the requested regression suites.
All three qualifications remain unresolved. No dedicated investigation,
authentication change, dependency upgrade or warning suppression was performed.

## Q15-A — authentication

The [final Bridge run](bridge.txt) recorded five unexpected X509Token
AuthHeader rejections during preferred Bridge return, two at lines 364 and
366 and three at 396, 398 and 404. The adjacent diagnostics include three
ArrayIndexOutOfBoundsException messages, one BadPaddingException and one
IllegalBlockSizeException. The log establishes temporal proximity only.
The X509Token concurrency hypothesis remains unconfirmed. In contrast,
the [native regression](native-final.txt) lines 161–163 show the expected
rejection from the deliberately mismatched AUTH control. The separate
invalid certificate and incorrect identity controls remain enabled.

## Q15-B — discovery and routing

[Final Bridge](bridge.txt) lines 306, 370 and 543 record three JOIN
exhaustions. The first two occurred during preferred return and the third
after total outage. At lines 472–478, returning PID 509057 reported three
links in each domain, with view sizes 1, 1, 1, 3, 3, 4. Its OPERATIONAL
assessment reflects a fixture with no required remote peers. After total
outage, PID 515374 reported six singleton views and one link per domain
(lines 565–571). The [earlier successful run](bridge-third.txt) also
recorded JOIN exhaustion at line 314. Exchange success in a tested
domain cannot establish convergence in the other views.

## Q15-C — router restoration

[Native](native-final.txt) lines 171–176 demonstrated 3 → 2 → 3 and
0 → 3 links with successful functional checks. The three successive
Bridge starts sampled one, two and three links respectively. The first
two reported DEGRADED, the third OPERATIONAL. The single returning Bridge
after total outage reported DEGRADED. These samples do not establish
continuous redundancy, all router registrations or reliable restoration
reporting across every surviving member.

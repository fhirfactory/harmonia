#!/usr/bin/env python3
# Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
"""Check rendered local source links without treating code/provenance text as links."""
import argparse
from pathlib import Path
from urllib.parse import unquote,urlsplit
import markdown
from lxml import html
import architecture_continuum as c
import ea_references


def verify(root=c.ROOT):
    _,elements=c.load(root);missing=[];anchors=[];checked=0;historical=0;promoted=0;context=0
    authority, history=ea_references.load_routes(root)
    archive=0; history_issues=[]
    for cid,(m,body,path) in elements.items():
        doc=html.fragment_fromstring(markdown.markdown(body,extensions=['tables','fenced_code']),create_parent='div')
        for node in doc.iter('a'):
            target=node.get('href')
            if not target:continue
            url=urlsplit(target)
            if url.scheme or target.startswith('//'):continue
            dest=(path.parent/unquote(url.path)).resolve() if url.path else path
            try:
                current, fragment=ea_references.route(root,dest,url.fragment,authority,history)
            except ValueError as exc:
                history_issues.append({'canonicalId':cid,'target':target,'reason':str(exc)})
                continue
            if isinstance(current,str):
                archive+=1
                continue
            promoted+=current!=dest
            dest=current
            # Canonical definitions retain their exact repository-instruction
            # source citation. AGENTS still governs agent work; link checking
            # neither interprets that instruction nor requires its source copy.
            if dest == root/'AGENTS.md':
                context+=1
                continue
            if ea_references.historical_target(root,dest):
                historical+=1
                continue
            checked+=1
            if not dest.exists():missing.append({'canonicalId':cid,'target':target});continue
            if fragment and dest.suffix=='.md':
                if unquote(fragment) not in ea_references.anchors(dest.read_text()):anchors.append({'canonicalId':cid,'target':target})
    return {'status':'PASS' if not missing and not anchors and not history_issues else 'FAIL','renderedLocalLinksChecked':checked,'promotedAuthorityLinks':promoted,'historicalProvenanceLinks':historical,'indexedHistoricalLinks':archive,'repositoryInstructionSourceCitations':context,'missingTargetFiles':missing,'unresolvedAnchors':anchors,'unresolvedHistoryLinks':history_issues,'limit':'Maintained targets and indexed archive locators are checked offline. Network access and recovery of historical bytes are verified separately.'}

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--report',type=Path,required=True);a=p.parse_args()
    result=verify();a.report.write_bytes(c.encoded(result));print(result['status']);raise SystemExit(0 if result['status']=='PASS' else 1)

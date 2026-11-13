#!/usr/bin/env python3
"""Scenario E2E riproducibile: necessita di backend avviato su localhost:8080.
Nessun dato reale; niente invii al CSIRT. Log salvato in trace_demo_generated.json.
"""
import json
from datetime import datetime
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import HTTPError

BASE='http://127.0.0.1:8080'
TRACE=[]

def request(method,path,payload=None):
    data=None if payload is None else json.dumps(payload).encode('utf8')
    req=Request(BASE+path,data=data,method=method,headers={'Content-Type':'application/json'})
    try:
        with urlopen(req,timeout=12) as r: return json.loads(r.read().decode('utf8'))
    except HTTPError as e:
        raise RuntimeError(f'{method} {path}: {e.code} {e.read().decode()}') from e

def record(event,obj):
    output={'event':event,'recordedAt':datetime.now().isoformat(timespec='seconds'),'data':obj}
    TRACE.append(output)
    print(event,json.dumps(obj,ensure_ascii=False))

services=request('GET','/api/services')
service=next(s for s in services if s['serviceName']=='Logistica e magazzino')
base={
 'incidentCode':'DEMO-QILIN-ANON-'+datetime.now().strftime('%Y%m%d%H%M%S'),
 'occurredAt':'2026-01-20T00:55:00','detectedAt':'2026-01-20T09:30:00',
 'affectedServiceId':service['id'],'contactRole':'Referente CSIRT (fittizio)',
 'description':'Ransomware in azienda manifatturiera simulata; dati anonimizzati',
 'usersImpacted':30,'observedOutageMinutes':3330,
 'confirmedDisclosure':False,'confirmedIntegrityLoss':False,'potentialExfiltration':True,
 'currentClassification':'IS-3',
 'impactDescription':'Rete, amministrazione e magazzino non disponibili per 55h30.',
 'mitigationActions':'Isolamento apparati, controllo backup, ripristino.',
 'rootCause':'Punto di ingresso non ancora verificato.',
 'recoveryActions':'Recupero servizi e rotazione password.',
 'crossBorderImpact':'Nessuno conosciuto nella simulazione'}
incident=request('POST','/api/incidents',base)
iid=incident['id']
record('INCIDENT_CREATED',{'incidentId':iid,'classification':incident['currentClassification']})
record('ASSESSMENT',request('GET',f'/api/incidents/{iid}/eligibility'))
record('DEADLINES',request('GET',f'/api/incidents/{iid}/deadlines'))
for phase in ('PRE','N72'):
    d=request('POST',f'/api/incidents/{iid}/documents?phase={phase}&mode=SIMULATED_SENT')
    record('DOCUMENT_SIMULATED_SENT',{'documentId':d['id'],'phase':phase,'versionNo':d['versionNo'],'status':d['documentStatus'],'sha256':d['sha256']})
initial=request('GET',f'/api/incidents/{iid}/documents')
original72=next(d for d in initial if d['phase']=='N72')
record('BEFORE_RECLASSIFICATION',{'currentClassification':'IS-3','n72Version':original72['versionNo'],'n72DocumentId':original72['id'],'n72Hash':original72['sha256']})
base['confirmedDisclosure']=True
updated=request('PUT',f'/api/incidents/{iid}',base)
record('NEW_EVIDENCE_SIMULATED',{'confirmedDisclosure':updated['confirmedDisclosure'],'currentClassification':updated['currentClassification']})
change=request('POST',f'/api/incidents/{iid}/reclassifications',{'newCode':'IS-1','reason':'SIMULAZIONE: nuovi elementi dimostrano perdita di riservatezza verso l esterno.'})
record('RECLASSIFIED',{'previousCode':change['previousCode'],'newCode':change['newCode'],'reason':change['reason'],'changedAt':change['changedAt']})
new72draft=request('POST',f'/api/incidents/{iid}/documents?phase=N72&mode=DRAFT')
record('NEW_N72_DRAFT',{'id':new72draft['id'],'version':new72draft['versionNo'],'status':new72draft['documentStatus']})
final=request('POST',f'/api/incidents/{iid}/documents?phase=FINAL&mode=SIMULATED_SENT')
record('FINAL_SIMULATED_SENT',{'documentId':final['id'],'version':final['versionNo'],'hash':final['sha256']})
after=request('GET',f'/api/incidents/{iid}/documents')
original72after=next(d for d in after if d['id']==original72['id'])
record('AFTER_RECLASSIFICATION',{'oldN72Id':original72after['id'],'oldN72ShaUnchanged':original72after['sha256']==original72['sha256'],'oldN72CategoryStillIS3':'"classification" : "IS-3"' in original72after['jsonPayload'],'newFinalId':final['id'],'newFinalCategory':'IS-1'})
output=Path(__file__).resolve().parent/'trace_demo_generated.json'
output.write_text(json.dumps({'simulationOnly':True,'trace':TRACE},ensure_ascii=False,indent=2),encoding='utf8')
print('Traccia salvata:',output)

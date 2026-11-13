let currentId=null;
const $=id=>document.getElementById(id);
const log=obj=>{ $('result').textContent=typeof obj==='string'?obj:JSON.stringify(obj,null,2); };
async function api(path,method='GET',data){
  const r=await fetch(path,{method,headers:data?{'Content-Type':'application/json'}:{},body:data?JSON.stringify(data):undefined});
  const raw=await r.text(); let result;
  try{result=JSON.parse(raw)}catch{result=raw}
  if(!r.ok)throw new Error(result.error||raw||`HTTP ${r.status}`);
  return result;
}
async function run(fn){try{await fn()}catch(e){log(`ERRORE: ${e.message}`)}}
function formData(){const f=new FormData($('incidentForm'));return {
 incidentCode:f.get('incidentCode'),occurredAt:f.get('occurredAt')+':00',detectedAt:f.get('detectedAt')+':00',
 affectedServiceId:Number(f.get('affectedServiceId')),contactRole:f.get('contactRole'),description:f.get('description'),
 usersImpacted:Number(f.get('usersImpacted')),observedOutageMinutes:Number(f.get('observedOutageMinutes')),
 confirmedDisclosure:f.has('confirmedDisclosure'),confirmedIntegrityLoss:f.has('confirmedIntegrityLoss'),
 potentialExfiltration:f.has('potentialExfiltration'),currentClassification:f.get('currentClassification'),
 impactDescription:f.get('impactDescription'),mitigationActions:f.get('mitigationActions'),rootCause:f.get('rootCause'),
 recoveryActions:f.get('recoveryActions'),crossBorderImpact:f.get('crossBorderImpact'),
 tcAcnTags:Array.from($('tcAcnSelect').selectedOptions).map(o=>o.value)};}
async function refreshDocuments(){if(!currentId)return;let docs=await api(`/api/incidents/${currentId}/documents`);
 $('documents').innerHTML=docs.length?docs.map(d=>`<div class="document"><strong>${d.phase} v${d.versionNo}</strong> · ${d.documentStatus}<a href="/api/documents/${d.id}/pdf" target="_blank">PDF</a><a href="/api/documents/${d.id}/json" target="_blank">JSON</a><br>SHA-256: ${d.sha256.slice(0,18)}…</div>`).join(''):'Nessun documento.';}
async function init(){
 const services=await api('/api/services');$('serviceSelect').innerHTML=services.map(s=>`<option value="${s.id}">${s.serviceName} · SL ${s.expectedServiceMinutes} min</option>`).join('');
 $('serviceSelect').value=String(services.find(s=>s.serviceName==='Logistica e magazzino')?.id||services[0].id);
 const categories=await api('/api/taxonomy'); $('categorySelect').innerHTML=categories.map(c=>`<option value="${c.code}">${c.code}</option>`).join('');$('categorySelect').value='IS-3';
 const tcCount=await api('/api/tc-acn/count');
 const attr=await api('/api/tc-acn/attributes');
 $('tcAcnSelect').innerHTML=attr.map(a=>`<option value='acn:${a.predicate}="${a.valueCode}"'>${a.predicate} — ${a.expanded}</option>`).join('');
 const suggested=['acn:impact="availability"','acn:malicious-code="ransomware"','acn:availability="data-encryption"'];
 Array.from($('tcAcnSelect').options).forEach(opt=>opt.selected=suggested.includes(opt.value));
 $('tcAcnScope').textContent=`TC-ACN: ${tcCount.valuesLoaded}/${tcCount.valuesExpected} valori, ${tcCount.predicatesLoaded}/${tcCount.predicatesExpected} predicati · ${tcCount.mode=== 'SAMPLE_ONLY'?'CAMPIONE NON COMPLETO':'import completo'}`;
 const count=await api('/api/taxonomy/count');$('status').textContent=`Tassonomia ${count.version} · categorie ${count.categories} · sottocategorie ${count.subcategories} · acquisita ${count.acquiredOn}`;
}
$('incidentForm').addEventListener('submit',e=>{e.preventDefault();run(async()=>{let data=formData();let i=await api(currentId?`/api/incidents/${currentId}`:'/api/incidents',currentId?'PUT':'POST',data);currentId=i.id;$('activeId').textContent=`Incidente #${currentId} · ${i.incidentCode}`;log(i);await refreshDocuments();})});
$('evaluate').onclick=()=>run(async()=>{if(!currentId)throw Error('Salvare prima un incidente');log(await api(`/api/incidents/${currentId}/eligibility`));});
$('deadlines').onclick=()=>run(async()=>{if(!currentId)throw Error('Salvare prima un incidente');log(await api(`/api/incidents/${currentId}/deadlines`));});
$('matrix').onclick=()=>location.href='/api/validation-matrix.csv';
async function build(mode){if(!currentId)throw Error('Salvare prima un incidente');let phase=$('phase').value;
 const d=await api(`/api/incidents/${currentId}/documents?phase=${phase}&mode=${mode}`,'POST');log({id:d.id,phase:d.phase,version:d.versionNo,status:d.documentStatus,sha256:d.sha256});await refreshDocuments();}
$('draft').onclick=()=>run(()=>build('DRAFT'));
$('sent').onclick=()=>run(()=>build('SIMULATED_SENT'));
$('reclass').onclick=()=>run(async()=>{if(!currentId)throw Error('Salvare prima un incidente');let c=await api(`/api/incidents/${currentId}/reclassifications`,'POST',{newCode:$('newCode').value,reason:$('reason').value});$('categorySelect').value=c.newCode;log(c);});
init().catch(e=>log(`Impossibile avviare: ${e.message}`));

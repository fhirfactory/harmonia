package net.fhirfactory.harmonia.kleio.persistence;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.context.support.DefaultProfileValidationSupport;
import ca.uhn.fhir.validation.FhirValidator;
import ca.uhn.fhir.validation.ValidationResult;
import net.fhirfactory.harmonia.model.core.information.entity.AuditParcel;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.AuditParcelContent;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContainerMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.Content;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentDetail;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.ContentMetadata;
import net.fhirfactory.harmonia.model.core.information.entity.datatypes.SecurityMetadata;
import net.fhirfactory.harmonia.model.core.naming.Topic;
import net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference;
import org.hl7.fhir.r5.model.AuditEvent;
import org.hl7.fhir.r5.model.Base64BinaryType;
import org.hl7.fhir.r5.model.CodeType;
import org.hl7.fhir.r5.model.Coding;
import org.hl7.fhir.r5.model.Patient;
import org.hl7.fhir.common.hapi.validation.support.CommonCodeSystemsTerminologyService;
import org.hl7.fhir.common.hapi.validation.support.InMemoryTerminologyServerValidationSupport;
import org.hl7.fhir.common.hapi.validation.support.ValidationSupportChain;
import org.hl7.fhir.common.hapi.validation.validator.FhirInstanceValidator;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestDatabase.*;
import static net.fhirfactory.harmonia.kleio.persistence.PostgreSqlAuditStoreTestFixtures.*;
import net.fhirfactory.harmonia.kleio.fhir.*;
import java.util.*;
public class More {
 public static void main(String[] args) throws Exception {
 var ctx=FhirContext.forR5();
 var validator=ctx.newValidator().registerValidatorModule(new FhirInstanceValidator(new ValidationSupportChain(new DefaultProfileValidationSupport(ctx),new InMemoryTerminologyServerValidationSupport(ctx),new CommonCodeSystemsTerminologyService(ctx))));
 var mapper=new AuditEventMapper();
 var audit=AuditParcel.auditCompartmentTopic();
 var assurance=AuditParcel.assuranceCompartmentTopic();
 System.out.println(audit.getCanonicalNameWithVersion()+" "+assurance.getCanonicalNameWithVersion());
 var b=new byte[]{0,-1,-128,65};
 var p=parcel(UUID.randomUUID(),b,Map.of(2,DETECTOR,7,KLEIO_INSTANCE,10,DETECTOR));
 for(var l:List.of(List.of(audit,audit),List.of(assurance),List.of(audit,classification())))try{System.out.println("members="+l.size()+" accepted="+withSecurity(p,SecurityMetadata.of(l)).getSecurityMetadata().getRequirements().size());}catch(Exception e){System.out.println("rejected "+e.getClass());}
 try{start();
 var s=store(dataSource);
 var dual=SecurityMetadata.of(List.of(audit,assurance));
 var a=withSecurity(p,dual);
 var orig=a.getOrigin();
 var alt=new SoftwareComponentInstanceReference("harmonia",orig.concept(),orig.id());
 var changed=withOrigin(a,alt);
 System.out.println("caseDistinct="+!changed.sameAssertion(a));
 var hs=new HashSet<>(List.of(a)); int hash=a.hashCode();
 b[0]=42; a.getInformation().getContent().getData().get()[0]=42;
 try{a.getRouting().clear();}catch(UnsupportedOperationException ok){}
 System.out.println("hash set stable="+(hs.contains(a)&&hash==a.hashCode()&&a.getRouting().size()==3&&a.getInformation().getContent().getData().get()[0]==0));
 for(var topic:List.of(audit,assurance)){
 var t=Topic.fromCanonicalNameWithVersion(topic.getCanonicalNameWithVersion());
 System.out.println("topic roundtrip="+t.getEntries().equals(topic.getEntries()));
 try{var wrong=Topic.fromCanonicalNameWithVersion(topic.getCanonicalNameWithVersion().replace("001","002"));
 withSecurity(p,SecurityMetadata.of(topic==audit?List.of(wrong):List.of(audit,wrong))); System.out.println("accepted wrong version");}catch(Exception ok){System.out.println("rejected wrong version");}
 }
 for(byte[] v:List.of(new byte[]{65,-61,-87,10},new byte[]{65,-23,10},new byte[]{0,-1,-127,65}))System.out.println(AuditParcelContent.checksum(v));
 var id=a.getIdentifier();
 var uncertain=store(PostgreSqlAuditStoreFaultInjection.loseCommitAcknowledgement(dataSource)).establish(a,DETECTOR);
 var original=s.retrieve(id).orElseThrow();
 var retry=store(dataSource).establish(a,DETECTOR);
 System.out.println("uncertainty="+uncertain.status()+" established="+retry.status()+" identical="+original.equals(retry.persistedParcel().get())+" rows="+rowCount("kleio.audit_value",id));
 String json=s.retrieveNativeAuditEvent(id).orElseThrow();
 for(int i=0;i<10;i++){
 var event=mapper.parseEvent(json);
 var detail=event.getEntityFirstRep().getDetailFirstRep();
 var type=detail.getType().getCodingFirstRep();
 var code=event.getCode().getCodingFirstRep();
 switch(i){
 case 0->event.setCode(null);
 case 1->detail.setType(null);
 case 2->type.setCode("Capture");
 case 3->code.setCode("CapturedContent");
 case 4->event.getEntityFirstRep().addDetail(detail.copy());
 case 5->event.getCode().addCoding(code.copy());
 case 6->type.setVersion(null);
 case 7->code.setVersion(null);
 case 8->code.setCode("110100");
 case 9->type.setCode("110100");
 }
 try{mapper.verify(ctx.newJsonParser().encodeResourceToString(event),original,DETECTOR);System.out.println("accepted mutation "+i);}catch(IllegalArgumentException ok){System.out.println("rejected mutation "+i);}
 }
 var meta=store(PostgreSqlAuditStoreFaultInjection.rejectValueReads(dataSource));
 for(int i=0;i<7;i++){
 var q=new net.fhirfactory.harmonia.kleio.core.AuditContextQuery(Optional.of(CAPTURED_AT.plusNanos(i==1?1:0)),Optional.of(CAPTURED_AT.plusNanos(2)),Optional.of(i==2?alt:i==3?componentWithVersion("capture-origin",1,"000.002"):orig),Optional.of(i==4?audit:classification()),Optional.of(i==5?orig:DETECTOR),Optional.of(i==6?classification():assurance),10);
 System.out.println("query "+i+" rows="+meta.selectMetadata(q).size());
 }
 System.out.println("dual retrieved="+original.getSecurityMetadata().equals(dual));
 System.out.println("postgres="+database.execInContainer("postgres","--version").getStdout());
}finally{stop();}}}

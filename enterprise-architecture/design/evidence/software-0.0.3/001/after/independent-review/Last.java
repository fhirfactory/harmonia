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
public class Last {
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
 var info=p.getInformation();
 var hash=info.getAuditChecksum();
 var copy=AuditParcelContent.of(info.getContainerMetadata(),info.getContentMetadata(),Content.inline(b),hash);
 System.out.println("independent equal="+(copy.equals(info)&&info.equals(copy)&&new HashSet<>(List.of(copy,info)).size()==1));
 var refs=new LinkedHashMap<URI,byte[]>();
 for(String l:List.of("https://example.invalid/Patient/1/_history/7","urn:uuid:"+UUID.randomUUID(),"https://example.invalid/Patient/1"))refs.put(URI.create(l),b);
 for(var loc:refs.keySet()){
 var ref=Content.reference(loc);
 var m=AuditParcelContent.of(info.getContainerMetadata(),info.getContentMetadata(),ref,AuditParcelContent.checksum(refs.get(loc)));
 var wrong=AuditParcelContent.of(info.getContainerMetadata(),info.getContentMetadata(),ref,"sha-256:"+"0".repeat(64));
 System.out.println("alias hash="+m.getAuditChecksum().equals(hash)+" checksum distinct="+!wrong.equals(m));
 for(var item:List.of(m,wrong)){
 var id=UUID.randomUUID();
 var rp=AuditParcel.captured(id,CAPTURED_AT,p.getOrigin(),Map.of(),classification(),parcelSecurity(),item);
 System.out.println("reference="+s.establish(rp,DETECTOR).status()+" rows="+rowCount("kleio.audit_context",id)+","+rowCount("kleio.audit_value",id));}
 }
 var captured=AuditParcel.captured(p.getIdentifier(),CAPTURED_AT,p.getOrigin(),Map.of(),null,parcelSecurity(),copy);
 var saved=s.establish(captured,DETECTOR).persistedParcel().get();
 System.out.println("empty route/no classification restored="+saved.equals(s.retrieve(p.getIdentifier()).get()));
 var variant=withContainer(p,ContainerMetadata.of(classification(),info.getContainerMetadata().getContainerSchema(),"text/plain"));
 System.out.println("metadata stable="+hash.equals(variant.getInformation().getAuditChecksum()));
 try{s.establish(p,null);System.out.println("detector accepted");}catch(NullPointerException e){System.out.println("detector rejected");}
 try{withSecurity(p,SecurityMetadata.none());System.out.println("empty accepted");}catch(IllegalArgumentException|IllegalStateException e){System.out.println("empty rejected");}catch(RuntimeException e){System.out.println("empty rejected "+e.getClass());}
 }finally{stop();}}}

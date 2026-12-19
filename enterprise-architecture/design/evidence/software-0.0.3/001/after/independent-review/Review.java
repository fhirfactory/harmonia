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
public class Review {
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
 for(var a:List.of(withSecurity(p,SecurityMetadata.of(List.of(audit,assurance))),parcel(UUID.randomUUID(),new byte[0],Map.of()),parcelWithSourceSecurity(UUID.randomUUID()))){
 var id=a.getIdentifier();
 var result=s.establish(a,DETECTOR);
 System.out.println("length="+a.getInformation().getContent().getInlineByteLength()+" result="+result.status()+" reason="+result.failureCode());
 if(result.persistedParcel().isEmpty()) continue;
 assertStoredValueIsExactAndUnique(id,a.getInformation().getContent().getData().get());
 String json=s.retrieveNativeAuditEvent(id).orElseThrow();
 var vr=validator.validateWithResult(json);
 System.out.println("valid="+vr.isSuccessful()+" "+vr.getMessages().stream().filter(m->m.getSeverity().toString().matches("ERROR|FATAL")).map(m->m.getMessage()).toList());
 System.out.println("detail="+json.substring(json.lastIndexOf("\"detail\""))+" checksum="+a.getInformation().getAuditChecksum()+" replay="+s.establish(a,DETECTOR).equals(result));
 if(id.equals(p.getIdentifier())){
 for(String sub:List.of("CapturedContent","Capture","110100",""))try{mapper.verify(json.replace("\"CapturedContent\"","\""+sub+"\""),result.persistedParcel().get(),DETECTOR);System.out.println("accepted "+sub);}catch(Exception e){System.out.println("rejected "+sub);}
 System.out.println("one byte "+s.establish(withSecurity(parcel(id,new byte[]{0,-1,-127,65},p.getRouting()),a.getSecurityMetadata()),DETECTOR).failureCode());
 System.out.println("different detector "+s.establish(a,KLEIO_INSTANCE).failureCode());
 }
 }
 }finally{stop();}
 }
}

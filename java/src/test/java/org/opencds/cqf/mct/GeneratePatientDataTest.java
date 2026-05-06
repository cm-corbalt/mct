package org.opencds.cqf.mct;

import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Group;
import org.hl7.fhir.r4.model.Patient;
import org.junit.jupiter.api.Test;
import org.opencds.cqf.cql.engine.data.CompositeDataProvider;
import org.opencds.cqf.cql.engine.fhir.model.R4FhirModelResolver;
import org.opencds.cqf.cql.engine.retrieve.RetrieveProvider;
import org.opencds.cqf.mct.service.PatientDataGeneratorService;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratePatientDataTest {

   @Test
   void generatePatientDataIncludesGroupWithAllPatients() throws Exception {
      Bundle result = new PatientDataGeneratorService(buildDataProvider()).generatePatientData(10);

      List<Patient> patients = result.getEntry().stream()
              .map(Bundle.BundleEntryComponent::getResource)
              .filter(Patient.class::isInstance)
              .map(Patient.class::cast)
              .collect(Collectors.toList());
      List<Bundle.BundleEntryComponent> groupEntries = result.getEntry().stream()
              .filter(entry -> entry.getResource() instanceof Group)
              .collect(Collectors.toList());

      assertEquals(1, groupEntries.size());
      Group group = (Group) groupEntries.get(0).getResource();
      assertEquals(Group.GroupType.PERSON, group.getType());
      assertTrue(group.getActual());
      assertTrue(group.getActive());
      assertEquals(patients.size(), group.getQuantity());
      assertEquals(Bundle.HTTPVerb.PUT, groupEntries.get(0).getRequest().getMethod());
      assertEquals("Group/" + group.getIdElement().getIdPart(), groupEntries.get(0).getRequest().getUrl());

      Set<String> patientReferences = patients.stream()
              .map(patient -> "Patient/" + patient.getIdElement().getIdPart())
              .collect(Collectors.toSet());
      Set<String> groupReferences = group.getMember().stream()
              .map(member -> member.getEntity().getReference())
              .collect(Collectors.toSet());

      assertEquals(patientReferences, groupReferences);
      assertEquals(patients.size(), groupReferences.size());
   }

   private static CompositeDataProvider buildDataProvider() {
      RetrieveProvider retrieveProvider = (context, contextPath, contextValue, dataType, templateId, codePath,
              codes, valueSet, datePath, dateLowPath, dateHighPath, dateRange) -> Collections.emptyList();
      return new CompositeDataProvider(new R4FhirModelResolver(), retrieveProvider);
   }
}

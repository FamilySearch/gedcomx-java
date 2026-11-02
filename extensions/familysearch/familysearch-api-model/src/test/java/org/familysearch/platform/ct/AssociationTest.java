package org.familysearch.platform.ct;

import java.io.StringReader;
import java.io.StringWriter;

import jakarta.xml.bind.JAXBContext;
import org.familysearch.platform.FamilySearchPlatform;
import org.gedcomx.Gedcomx;
import org.gedcomx.common.ResourceReference;
import org.gedcomx.common.URI;
import org.gedcomx.conclusion.Relationship;
import org.gedcomx.rt.GedcomNamespaceManager;
import org.gedcomx.rt.json.GedcomJacksonModule;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class AssociationTest {

  private static Gedcomx gedcomxWithAssociation() {
    Association association = new Association();
    association.setId("assoc-1");
    association.setPerson1(new ResourceReference(URI.create("#p1")));
    association.setPerson2(new ResourceReference(URI.create("#p2")));
    Gedcomx gedcomx = new Gedcomx();
    gedcomx.addExtensionElement(association);
    return gedcomx;
  }

  @Test
  void jsonUsesAssociationsKeyOnPlainGedcomx() {
    JsonMapper mapper = GedcomJacksonModule.createJsonMapper(Gedcomx.class, FamilySearchPlatform.class, Association.class);
    String json = mapper.writeValueAsString(gedcomxWithAssociation());

    assertTrue(json.contains("\"associations\""), json);
    assertFalse(json.contains("\"relationships\""), json);
    assertTrue(json.contains("\"assoc-1\""), json);
  }

  @Test
  void jsonReadAsFamilySearchPlatformFillsAssociations() {
    JsonMapper mapper = GedcomJacksonModule.createJsonMapper(Gedcomx.class, FamilySearchPlatform.class, Association.class);
    String json = mapper.writeValueAsString(gedcomxWithAssociation());

    FamilySearchPlatform fsp = mapper.readValue(json, FamilySearchPlatform.class);

    assertNotNull(fsp.getAssociations());
    assertEquals(1, fsp.getAssociations().size());
    Relationship read = fsp.getAssociations().get(0);
    assertEquals("assoc-1", read.getId());
    assertEquals(URI.create("#p1"), read.getPerson1().getResource());
    assertEquals(URI.create("#p2"), read.getPerson2().getResource());
  }

  @Test
  void jsonReadAsPlainGedcomxYieldsAssociationExtension() {
    JsonMapper mapper = GedcomJacksonModule.createJsonMapper(Gedcomx.class, FamilySearchPlatform.class, Association.class);
    String json = mapper.writeValueAsString(gedcomxWithAssociation());

    Gedcomx read = mapper.readValue(json, Gedcomx.class);

    assertEquals(1, read.findExtensionsOfType(Association.class).size());
    Association association = read.findExtensionsOfType(Association.class).get(0);
    assertEquals("assoc-1", association.getId());
    assertEquals(URI.create("#p1"), association.getPerson1().getResource());
    assertTrue(read.getRelationships() == null || read.getRelationships().isEmpty());
  }

  @Test
  void xmlUsesAssociationElementInFamilySearchNamespace() throws Exception {
    // Including FamilySearchPlatform brings Association into the context through @XmlSeeAlso; the production XML writer relies on this.
    JAXBContext context = JAXBContext.newInstance(Gedcomx.class, FamilySearchPlatform.class);
    StringWriter out = new StringWriter();
    context.createMarshaller().marshal(gedcomxWithAssociation(), out);
    String xml = out.toString();

    // the extension element is written in the FamilySearch namespace under the element name "association"
    String prefix = xml.replaceAll("(?s).*xmlns:(\\w+)=\"" + FamilySearchPlatform.NAMESPACE + "\".*", "$1");
    assertTrue(xml.contains("<" + prefix + ":association id=\"assoc-1\""), xml);
    assertFalse(xml.contains("<relationship"), xml);
  }

  @Test
  void xmlAssociationReadsBackAsFamilySearchPlatformAssociations() throws Exception {
    JAXBContext context = JAXBContext.newInstance(FamilySearchPlatform.class);
    String xml = "<familysearch xmlns=\"" + FamilySearchPlatform.NAMESPACE + "\">"
        + "<association id=\"assoc-1\"><person1 xmlns=\"http://gedcomx.org/v1/\" resource=\"#p1\"/></association></familysearch>";

    FamilySearchPlatform fsp = (FamilySearchPlatform) context.createUnmarshaller().unmarshal(new StringReader(xml));

    assertEquals(1, fsp.getAssociations().size());
    assertEquals("assoc-1", fsp.getAssociations().get(0).getId());
  }
}

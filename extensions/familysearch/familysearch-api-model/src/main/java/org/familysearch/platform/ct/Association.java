/**
 * Copyright Intellectual Reserve, Inc.
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.familysearch.platform.ct;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.gedcomx.conclusion.Relationship;
import org.gedcomx.rt.json.JsonElementWrapper;

/**
 * The FamilySearch-proprietary model for an association between two persons. It can be added as an extension element to a plain
 * {@link org.gedcomx.Gedcomx} and serializes with the same "associations" JSON key and fs:association XML element that
 * {@link org.familysearch.platform.FamilySearchPlatform#getAssociations()} uses.
 * <p>
 * Writing needs no setup, and JAXB contexts that include {@code FamilySearchPlatform} pick this class up through
 * {@code @XmlSeeAlso}. A Jackson reader that reads content as plain {@code Gedcomx} must register it, with
 * {@code GedcomJacksonModule.createJsonMapper(..., Association.class)} or
 * {@code GedcomNamespaceManager.registerKnownJsonType(Association.class)}. Without that, {@code associations} is silently
 * dropped, because {@code registerKnownJsonType} does not follow {@code @XmlSeeAlso}.
 */
@XmlRootElement(name = "association")
@JsonElementWrapper(name = "associations")
@XmlType(name = "Association")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "The FamilySearch-proprietary model for an association between two persons.")
public class Association extends Relationship {

    public Association() {
    }
}

/*
 * Copyright (c) 2017-2026 by Oliver Boehm
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * (c)reated 23.06.2017 by oboehm (ob@oasd.de)
 */
package de.jfachwert.net;

import de.jfachwert.AbstractFachwertTest;
import de.jfachwert.Text;
import de.jfachwert.post.Name;
import de.jfachwert.pruefung.NullValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import patterntesting.runtime.junit.ObjectTester;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-Teests fuer de.jfachwert.net.EMailAdresse.
 *
 * @author oboehm
 */
public final class EMailAdresseTest extends AbstractFachwertTest<String, Text> {

    private final EMailAdresse testAdresse = new EMailAdresse("test@jfachwert.de");

    /**
     * Zum Testen generieren wir eine gueltige Email-Adresse.
     *
     * @param code gueltie Email-Adresse
     * @return eine Test-Email-Adresse
     */
    @Override
    protected EMailAdresse createFachwert(String code) {
        return EMailAdresse.of(code);
    }

    /**
     * Liefert eine gueltige Email-Adresse.
     *
     * @return "test@jfachwert.de"
     */
    @Override
    protected String getCode() {
        return "test@jfachwert.de";
    }

    /**
     * Eine falsche E-Mail-Adresse sollte zurueckgewiesen werden.
     */
    @Test
    public void testInvalidEmailAdresse() {
        assertThrows(IllegalArgumentException.class, () -> EMailAdresse.of("gibts.net"));
    }

    @Test
    public void testInvalid() {
        EMailAdresse invalid = new EMailAdresse("gibts.net", new NullValidator<>());
        assertFalse(invalid.isValid());
    }

    /**
     * Testmethode fuer {@link EMailAdresse#getLocalPart()}.
     */
    @Test
    public void testGetLocalPart() {
        assertEquals("test", testAdresse.getLocalPart());
    }

    /**
     * Testmethode fuer {@link EMailAdresse#getDomainPart()}.
     */
    @Test
    public void testGetDomainPart() {
        assertEquals(new Domainname("jfachwert.de"), testAdresse.getDomainPart());
    }

    @Test
    public void testGetName() {
        EMailAdresse mailAdresse = EMailAdresse.of("o.boehm@optica.de");
        assertEquals(Name.of("O. Boehm"), mailAdresse.getName());
        assertEquals("O.", mailAdresse.getName().getVorname());
    }

    /**
     * Testfaelle fuer Issue #32.
     */
    @ParameterizedTest
    @ValueSource(strings = {"johnsmith@example.com",
            "<johnsmith@example.com>",
            "\"John Smith\" <johnsmith@example.com>",
            "John-Smith <johnsmith@example.com>",
            "\"Smith, John\" <johnsmith@example.com>"
    })
    public void testDisplaynameAndEmail(String emailAdresse) {
        EMailAdresse smith =  EMailAdresse.of(emailAdresse);
        assertEquals("johnsmith@example.com", smith.getEmail());
        assertEquals(Domainname.of("example.com"), smith.getDomainPart());
        assertEquals("johnsmith",  smith.getLocalPart());
        assertNotNull(smith.getDisplayname());
        assertEquals(emailAdresse, smith.toLongString());
        assertEquals("johnsmith@example.com", smith.toShortString());
    }

    @Test
    public void testEqualsDisplayname() {
        EMailAdresse smith = EMailAdresse.of("j.smith@example.com");
        EMailAdresse john = EMailAdresse.of("John Smith <j.smith@example.com>");
        ObjectTester.assertEquals(smith, john);
    }

    @Test
    public void testGetDisplayname() {
        EMailAdresse smith = EMailAdresse.of("John-Smith <johnsmith@example.com>");
        assertEquals("John-Smith", smith.getDisplayname());
    }

    @Test
    public void testTooLongEmailAdresse() {
        String zuLang = "a.".repeat(2000) + "@example.com";
        assertThrows(IllegalArgumentException.class, () -> EMailAdresse.of(zuLang));
        EMailAdresse invalid = new EMailAdresse(zuLang, new NullValidator<>());
        assertFalse(invalid.isValid());
    }

}

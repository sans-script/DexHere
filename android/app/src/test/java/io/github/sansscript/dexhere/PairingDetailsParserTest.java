package io.github.sansscript.dexhere;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public final class PairingDetailsParserTest {
    @Test
    public void parsesBrazilianPortugueseDialog() {
        PairingDetailsParser.Details details = PairingDetailsParser.parse(Arrays.asList(
                "Parear o dispositivo com código de pareamento", "Código de pareamento Wi\u2011Fi",
                "426120", "Endereço IP e porta", "192.168.1.4:41769"));
        assertEquals("192.168.1.4", details.host);
        assertEquals(41769, details.port);
        assertEquals("426120", details.code);
    }

    @Test
    public void parsesPortugueseCodeInLabel() {
        PairingDetailsParser.Details details = PairingDetailsParser.parse(Arrays.asList(
                "Emparelhar dispositivo", "Código de emparelhamento por Wi-Fi: 426120",
                "Enderec\u0327o IP e porta", "192.168.1.4:41769"));
        assertEquals("426120", details.code);
    }

    @Test
    public void parsesSamsungWirelessPairingDialog() {
        PairingDetailsParser.Details details = PairingDetailsParser.parse(Arrays.asList(
                "Pair with device", "Wi-Fi pairing code", "445196",
                "IP address & Port", "192.168.1.4:43735"));

        assertEquals("192.168.1.4", details.host);
        assertEquals(43735, details.port);
        assertEquals("445196", details.code);
    }

    @Test
    public void parsesOneUiDialogWithNonBreakingHyphen() {
        PairingDetailsParser.Details details = PairingDetailsParser.parse(Arrays.asList(
                "Pair with device", "Wi\u2011Fi pairing code", "426120",
                "IP address & Port", "192.168.1.4:41769"));

        assertEquals("192.168.1.4", details.host);
        assertEquals(41769, details.port);
        assertEquals("426120", details.code);
    }

    @Test
    public void ignoresNumbersOutsideThePairingDialog() {
        assertNull(PairingDetailsParser.parse(Arrays.asList(
                "Wireless debugging", "IP address & Port", "192.168.1.4:43735", "445196")));
    }

    @Test
    public void rejectsInvalidIpAndPort() {
        assertNull(PairingDetailsParser.parse(Arrays.asList(
                "Pair with device", "Wi-Fi pairing code", "445196",
                "IP address & Port", "999.168.1.4:70000")));
    }

    @Test
    public void rejectsCodeEmbeddedInOtherText() {
        List<String> dialog = Arrays.asList(
                "Pair with device", "Wi-Fi pairing code", "Code: 445196",
                "IP address & Port", "192.168.1.4:43735");
        assertNull(PairingDetailsParser.parse(dialog));
    }

    @Test
    public void validatesManualAddressAndPort() {
        org.junit.Assert.assertTrue(PairingDetailsParser.isValidHostPort("192.168.1.4", 43735));
        org.junit.Assert.assertFalse(PairingDetailsParser.isValidHostPort("999.168.1.4", 43735));
        org.junit.Assert.assertFalse(PairingDetailsParser.isValidHostPort("192.168.1.4", 70000));
    }
}

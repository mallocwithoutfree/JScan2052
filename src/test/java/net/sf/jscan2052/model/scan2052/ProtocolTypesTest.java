package net.sf.jscan2052.model.scan2052;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class ProtocolTypesTest {

    @Test
    void frequencyRoundTripsTheEightDigitWireFormat() {
        Frequency f = Frequency.parseWire("04625000");
        assertEquals("04625000", f.toWire());
        assertEquals("462.5000 MHz", f.toString());
    }

    @Test
    void frequencyFromWholeMegahertzMatchesTheLegacyLimitCommand() {
        // 2007 code built "LL" + "0430" + "0000" for 430 MHz.
        assertEquals("04300000", Frequency.ofMegahertz(430).toWire());
    }

    @Test
    void frequencyRejectsMalformedWireValues() {
        assertThrows(IllegalArgumentException.class, () -> Frequency.parseWire("4625000"));
        assertThrows(IllegalArgumentException.class, () -> Frequency.parseWire("0462500A"));
        assertThrows(IllegalArgumentException.class, () -> Frequency.ofMegahertz(-1));
        assertThrows(IllegalArgumentException.class, () -> Frequency.ofMegahertz(10_000));
    }

    @Test
    void channelRecordParsesChannelAndFrequency() {
        Optional<ChannelRecord> rec = ChannelRecord.parse("C123 F04625000 extra");
        assertTrue(rec.isPresent());
        assertEquals(123, rec.get().channel());
        assertEquals("462.5000 MHz", rec.get().frequency().toString());
        assertFalse(rec.get().isEmpty());
        assertEquals("C123 F04625000 extra", rec.get().raw());
    }

    @Test
    void channelRecordToleratesVariableSpacingLikeTheLegacyPattern() {
        assertEquals(7, ChannelRecord.parse("C007F00000000").orElseThrow().channel());
        assertEquals(7, ChannelRecord.parse("C007   F00000000").orElseThrow().channel());
    }

    @Test
    void channelRecordWithZeroFrequencyIsEmpty() {
        assertTrue(ChannelRecord.parse("C999 F00000000").orElseThrow().isEmpty());
    }

    @Test
    void channelRecordRejectsOtherLines() {
        assertTrue(ChannelRecord.parse("ERR").isEmpty());
        assertTrue(ChannelRecord.parse("SS04625000").isEmpty());
    }

    @Test
    void bankLettersAndNumbersFollowTheManual() {
        assertEquals('A', Bank.forNumber(1).letter());
        assertEquals('T', Bank.forNumber(20).letter());
        assertThrows(IllegalArgumentException.class, () -> Bank.forNumber(21));
    }

    @Test
    void keypadDigitsMapToBanksWithShiftSelectingElevenToTwenty() {
        assertEquals(Bank.A, Bank.forKeypadDigit(1, false));
        assertEquals(Bank.K, Bank.forKeypadDigit(1, true));
        assertEquals(Bank.J, Bank.forKeypadDigit(0, false));
        assertEquals(Bank.T, Bank.forKeypadDigit(0, true));
        assertThrows(IllegalArgumentException.class, () -> Bank.forKeypadDigit(10, false));
    }

    @Test
    void bankSelectionCodeIsAlphabeticalAndDeterministic() {
        assertEquals("ACT", Bank.selectionCode(EnumSet.of(Bank.T, Bank.C, Bank.A)));
        assertEquals("ABCDEFGHIJKLMNOPQRST", Bank.selectionCode(EnumSet.allOf(Bank.class)));
    }

    @Test
    void keyCommandsMatchTheManualKeyTable() {
        assertEquals("KEY00", Key.SCAN.command());
        assertEquals("KEY07", Key.HOLD.command());
        assertEquals("KEY08", Key.LIMIT.command());
        assertEquals("KEY14", Key.SHIFT.command());
    }
}

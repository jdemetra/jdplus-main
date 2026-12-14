/*
 * Copyright 2026 National Bank of Belgium
 *
 * Licensed under the EUPL, Version 1.2 or – as soon they will be approved
 * by the European Commission - subsequent versions of the EUPL (the "Licence");
 * You may not use this work except in compliance with the Licence.
 * You may obtain a copy of the Licence at:
 *
 * https://joinup.ec.europa.eu/software/page/eupl
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the Licence is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the Licence for the specific language governing permissions and
 * limitations under the Licence.
 */
package jdplus.x13.base.information;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;
import jdplus.toolkit.base.api.information.InformationSet;
import jdplus.toolkit.base.api.timeseries.TimeSelector;
import jdplus.x13.base.api.regarima.BasicSpec;
import org.junit.jupiter.params.provider.Arguments;

public class BasicSpecMappingTest {

    public BasicSpecMappingTest() {}

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource("provideArgumentsForNonLegacy")
    public void testWrite(int frequency, TimeSelector span, boolean preliminaryCheck, boolean preprocessing) {
        boolean verbose = true;

        BasicSpec spec = BasicSpec.builder()
                .frequency(frequency)
                .span(span)
                .preliminaryCheck(preliminaryCheck)
                .preprocessing(preprocessing)
                .build();

        InformationSet expResult = new InformationSet();
        expResult.add(BasicSpecMapping.FREQUENCY, frequency);
        expResult.add(BasicSpecMapping.SPAN, span);
        expResult.add(BasicSpecMapping.PRELIMINARYCHECK, preliminaryCheck);
        expResult.add(BasicSpecMapping.PREPROCESS, preprocessing);

        InformationSet result = BasicSpecMapping.write(spec, verbose);

        expResult.getDictionary();

        assertEqualsInformationSet(expResult, result);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource
    public void testWriteLegacy(
            int frequency, TimeSelector span, boolean preliminaryCheck, boolean preprocessing, TimeSelector expSpan) {
        boolean verbose = true;

        BasicSpec spec = BasicSpec.builder()
                .frequency(frequency)
                .span(span)
                .preliminaryCheck(preliminaryCheck)
                .preprocessing(preprocessing)
                .build();

        InformationSet expResult = new InformationSet();
        expResult.add(BasicSpecMapping.SPAN, expSpan);
        expResult.add(BasicSpecMapping.PRELIMINARYCHECK, preliminaryCheck);
        expResult.add(BasicSpecMapping.PREPROCESS, preprocessing);

        InformationSet result = BasicSpecMapping.writeLegacy(spec, verbose);

        expResult.getDictionary();

        assertEqualsInformationSet(expResult, result);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource("provideArgumentsForNonLegacy")
    public void testRead(int frequency, TimeSelector span, boolean preliminaryCheck, boolean preprocessing) {
        InformationSet info = new InformationSet();
        info.add(BasicSpecMapping.FREQUENCY, frequency);
        info.add(BasicSpecMapping.SPAN, span);
        info.add(BasicSpecMapping.PRELIMINARYCHECK, preliminaryCheck);
        info.add(BasicSpecMapping.PREPROCESS, preprocessing);

        BasicSpec expResult = BasicSpec.builder()
                .frequency(frequency)
                .span(span)
                .preliminaryCheck(preliminaryCheck)
                .preprocessing(preprocessing)
                .build();

        BasicSpec result = BasicSpecMapping.read(info);
        assertEquals(expResult, result);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.MethodSource
    public void testReadLegacy(
            TimeSelector span, boolean preliminaryCheck, boolean preprocessing, TimeSelector expSpan) {
        InformationSet info = new InformationSet();
        info.add(BasicSpecMapping.SPAN, span);
        info.add(BasicSpecMapping.PRELIMINARYCHECK, preliminaryCheck);
        info.add(BasicSpecMapping.PREPROCESS, preprocessing);

        BasicSpec expResult = BasicSpec.builder()
                .frequency(-1)
                .span(expSpan)
                .preliminaryCheck(preliminaryCheck)
                .preprocessing(preprocessing)
                .build();

        BasicSpec result = BasicSpecMapping.readLegacy(info);
        assertEquals(expResult, result);
    }

    private void assertEqualsInformationSet(InformationSet expResult, InformationSet result) {
        List<String> expDictionary = expResult.getDictionary();
        List<String> dictionary = result.getDictionary();

        assertEquals(expDictionary.size(), dictionary.size(), "Different size of InformationSet");

        for (String key : expDictionary) {
            Object expValue = expResult.get(key);
            Object value = result.get(key);
            assertEquals(expValue, value, "Different value for key " + key);
        }
    }

    private static Stream<Arguments> provideArgumentsForNonLegacy() {
        return Stream.of(
                Arguments.of(0, TimeSelector.all(), true, true),
                Arguments.of(0, TimeSelector.all(), false, true),
                Arguments.of(0, TimeSelector.all(), true, false),
                Arguments.of(0, TimeSelector.all(), false, false),
                Arguments.of(0, TimeSelector.from(LocalDateTime.of(1992, 1, 1, 0, 0)), true, true),
                Arguments.of(0, TimeSelector.to(LocalDateTime.of(1992, 1, 31, 0, 0)), true, true),
                Arguments.of(
                        0,
                        TimeSelector.between(LocalDateTime.of(1992, 1, 31, 0, 0), LocalDateTime.of(2000, 1, 31, 0, 0)),
                        true,
                        true),
                Arguments.of(0, TimeSelector.first(120), true, true),
                Arguments.of(0, TimeSelector.last(120), true, true),
                Arguments.of(0, TimeSelector.excluding(60, 60), true, true));
    }

    private static Stream<Arguments> testWriteLegacy() {
        return Stream.of(
                Arguments.of(0, TimeSelector.all(), true, true, TimeSelector.all()),
                Arguments.of(0, TimeSelector.all(), false, true, TimeSelector.all()),
                Arguments.of(0, TimeSelector.all(), true, false, TimeSelector.all()),
                Arguments.of(0, TimeSelector.all(), false, false, TimeSelector.all()),
                Arguments.of(
                        0,
                        TimeSelector.from(LocalDateTime.of(1992, 1, 1, 0, 0)),
                        true,
                        true,
                        TimeSelector.from(LocalDateTime.of(1992, 1, 1, 0, 0))),
                Arguments.of(
                        0,
                        TimeSelector.to(LocalDateTime.of(1992, 2, 1, 0, 0)),
                        true,
                        true,
                        TimeSelector.to(LocalDateTime.of(1992, 1, 31, 0, 0))),
                Arguments.of(
                        0,
                        TimeSelector.between(LocalDateTime.of(1992, 1, 1, 0, 0), LocalDateTime.of(2000, 2, 1, 0, 0)),
                        true,
                        true,
                        TimeSelector.between(LocalDateTime.of(1992, 1, 1, 0, 0), LocalDateTime.of(2000, 1, 31, 0, 0))),
                Arguments.of(0, TimeSelector.first(120), true, true, TimeSelector.first(120)),
                Arguments.of(0, TimeSelector.last(120), true, true, TimeSelector.last(120)),
                Arguments.of(0, TimeSelector.excluding(60, 60), true, true, TimeSelector.excluding(60, 60)));
    }

    private static Stream<Arguments> testReadLegacy() {
        return Stream.of(
                Arguments.of(TimeSelector.all(), true, true, TimeSelector.all()),
                Arguments.of(TimeSelector.all(), false, true, TimeSelector.all()),
                Arguments.of(TimeSelector.all(), true, false, TimeSelector.all()),
                Arguments.of(TimeSelector.all(), false, false, TimeSelector.all()),
                Arguments.of(
                        TimeSelector.from(LocalDateTime.of(1992, 1, 1, 0, 0)),
                        true,
                        true,
                        TimeSelector.from(LocalDateTime.of(1992, 1, 1, 0, 0))),
                Arguments.of(
                        TimeSelector.to(LocalDateTime.of(1992, 1, 31, 0, 0)),
                        true,
                        true,
                        TimeSelector.to(LocalDateTime.of(1992, 2, 1, 0, 0))),
                Arguments.of(
                        TimeSelector.between(LocalDateTime.of(1992, 1, 1, 0, 0), LocalDateTime.of(2000, 1, 31, 0, 0)),
                        true,
                        true,
                        TimeSelector.between(LocalDateTime.of(1992, 1, 1, 0, 0), LocalDateTime.of(2000, 2, 1, 0, 0))),
                Arguments.of(TimeSelector.first(120), true, true, TimeSelector.first(120)),
                Arguments.of(TimeSelector.last(120), true, true, TimeSelector.last(120)),
                Arguments.of(TimeSelector.excluding(60, 60), true, true, TimeSelector.excluding(60, 60)));
    }
}

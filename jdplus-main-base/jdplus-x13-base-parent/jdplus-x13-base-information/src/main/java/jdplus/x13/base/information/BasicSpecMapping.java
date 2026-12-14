/*
 * Copyright 2020 National Bank of Belgium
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

import java.util.Map;
import jdplus.toolkit.base.api.information.InformationSet;
import jdplus.toolkit.base.api.timeseries.TimeSelector;
import jdplus.x13.base.api.regarima.BasicSpec;

/**
 *
 * @author PALATEJ
 */
@lombok.experimental.UtilityClass
class BasicSpecMapping {

    final String SPAN = "span",
            PREPROCESS = "preprocess",
            PRELIMINARYCHECK = "preliminarycheck",
            FREQUENCY = "frequency";

    void fillDictionary(String prefix, Map<String, Class> dic) {
        dic.put(InformationSet.item(prefix, SPAN), TimeSelector.class);
        dic.put(InformationSet.item(prefix, PREPROCESS), Boolean.class);
        dic.put(InformationSet.item(prefix, PRELIMINARYCHECK), Boolean.class);
    }

    InformationSet write(BasicSpec spec, boolean verbose) {
        InformationSet info = new InformationSet();
        info.add(FREQUENCY, spec.getFrequency());
        if (verbose || spec.getSpan().getType() != TimeSelector.SelectionType.All) {
            info.add(SPAN, spec.getSpan());
        }
        if (verbose || spec.isPreprocessing() != BasicSpec.DEF_PREPROCESSING) {
            info.add(PREPROCESS, spec.isPreprocessing());
        }
        if (verbose || spec.isPreliminaryCheck() != BasicSpec.DEF_PRELIMINARYCHECK) {
            info.add(PRELIMINARYCHECK, spec.isPreliminaryCheck());
        }
        return info;
    }

    InformationSet writeLegacy(BasicSpec spec, boolean verbose) {
        InformationSet info = new InformationSet();
        TimeSelector span = spec.getSpan();
        if (verbose || span.getType() != TimeSelector.SelectionType.All) {
            if (span.getType() == TimeSelector.SelectionType.To
                    || span.getType() == TimeSelector.SelectionType.Between) {
                span = span.toBuilder().d1(span.getD1().minusDays(1)).build();
            }
            info.add(SPAN, span);
        }
        if (verbose || spec.isPreprocessing() != BasicSpec.DEF_PREPROCESSING) {
            info.add(PREPROCESS, spec.isPreprocessing());
        }
        if (verbose || spec.isPreliminaryCheck() != BasicSpec.DEF_PRELIMINARYCHECK) {
            info.add(PRELIMINARYCHECK, spec.isPreliminaryCheck());
        }
        return info;
    }

    BasicSpec read(InformationSet info) {

        if (info == null) {
            return BasicSpec.DEFAULT_ENABLED;
        }

        BasicSpec.Builder builder = BasicSpec.builder();
        Integer freq = info.get(FREQUENCY, Integer.class);
        if (freq != null) {
            builder.frequency(freq);
        } else {
            builder.frequency(-1);
        }
        TimeSelector span = info.get(SPAN, TimeSelector.class);
        if (span != null) {
            builder.span(span);
        }
        Boolean preprocess = info.get(PREPROCESS, Boolean.class);
        if (preprocess != null) {
            builder.preprocessing(preprocess);
        }
        Boolean preliminaryChecks = info.get(PRELIMINARYCHECK, Boolean.class);
        if (preliminaryChecks != null) {
            builder.preliminaryCheck(preliminaryChecks);
        }
        return builder.build();
    }

    BasicSpec readLegacy(InformationSet info) {

        if (info == null) {
            return BasicSpec.DEFAULT_ENABLED;
        }

        BasicSpec.Builder builder = BasicSpec.builder();
        builder.frequency(-1);
        TimeSelector span = info.get(SPAN, TimeSelector.class);
        if (span != null) {
            if (span.getType() == TimeSelector.SelectionType.To
                    || span.getType() == TimeSelector.SelectionType.Between) {
                span = span.toBuilder().d1(span.getD1().plusDays(1)).build();
            }

            builder.span(span);
        }
        Boolean preprocess = info.get(PREPROCESS, Boolean.class);
        if (preprocess != null) {
            builder.preprocessing(preprocess);
        }
        Boolean preliminaryChecks = info.get(PRELIMINARYCHECK, Boolean.class);
        if (preliminaryChecks != null) {
            builder.preliminaryCheck(preliminaryChecks);
        }
        return builder.build();
    }
}

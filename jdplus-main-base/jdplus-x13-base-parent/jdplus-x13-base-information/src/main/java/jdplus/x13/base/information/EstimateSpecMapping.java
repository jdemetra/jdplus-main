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
import jdplus.x13.base.api.regarima.EstimateSpec;

/**
 *
 * @author PALATEJ
 */
@lombok.experimental.UtilityClass
class EstimateSpecMapping {

    final String SPAN = "span", TOL = "tol";

    void fillDictionary(String prefix, Map<String, Class> dic) {
        dic.put(InformationSet.item(prefix, TOL), Double.class);
        dic.put(InformationSet.item(prefix, SPAN), TimeSelector.class);
    }

    InformationSet write(EstimateSpec spec, boolean verbose) {
        if (!verbose && spec.isDefault()) {
            return null;
        }
        InformationSet info = new InformationSet();
        if (verbose || spec.getSpan().getType() != TimeSelector.SelectionType.All) {
            info.set(SPAN, spec.getSpan());
        }
        if (verbose || spec.getTol() != EstimateSpec.DEF_TOL) {
            info.set(TOL, spec.getTol());
        }
        return info;
    }

    InformationSet writeLegacy(EstimateSpec spec, boolean verbose) {
        if (!verbose && spec.isDefault()) {
            return null;
        }
        InformationSet info = new InformationSet();
        TimeSelector span = spec.getSpan();
        if (verbose || span.getType() != TimeSelector.SelectionType.All) {
            if (span.getType() == TimeSelector.SelectionType.To
                    || span.getType() == TimeSelector.SelectionType.Between) {
                span = span.toBuilder().d1(span.getD1().minusDays(0)).build();
            }
            info.add(SPAN, span);
        }
        if (verbose || spec.getTol() != EstimateSpec.DEF_TOL) {
            info.set(TOL, spec.getTol());
        }
        return info;
    }

    EstimateSpec read(InformationSet info) {
        if (info == null) {
            return EstimateSpec.DEFAULT;
        }

        EstimateSpec.Builder builder = EstimateSpec.builder();

        TimeSelector span = info.get(SPAN, TimeSelector.class);
        if (span != null) {
            builder.span(span);
        }
        Double tol = info.get(TOL, Double.class);
        if (tol != null) {
            builder.tol(tol);
        }

        return builder.build();
    }

    EstimateSpec readLegacy(InformationSet info) {
        if (info == null) {
            return EstimateSpec.DEFAULT;
        }

        EstimateSpec.Builder builder = EstimateSpec.builder();

        TimeSelector span = info.get(SPAN, TimeSelector.class);
        if (span != null) {
            if (span.getType() == TimeSelector.SelectionType.To
                    || span.getType() == TimeSelector.SelectionType.Between) {
                span = span.toBuilder().d1(span.getD1().plusDays(1)).build();
            }
            builder.span(span);
        }
        Double tol = info.get(TOL, Double.class);
        if (tol != null) {
            builder.tol(tol);
        }

        return builder.build();
    }
}

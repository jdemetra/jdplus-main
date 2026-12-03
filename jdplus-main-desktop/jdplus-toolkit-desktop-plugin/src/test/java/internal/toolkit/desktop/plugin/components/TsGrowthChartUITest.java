package internal.toolkit.desktop.plugin.components;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import ec.util.chart.swing.JTimeSeriesChart;
import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;
import jdplus.toolkit.base.api.timeseries.Ts;
import jdplus.toolkit.base.api.timeseries.TsCollection;
import jdplus.toolkit.base.api.timeseries.TsData;
import jdplus.toolkit.base.api.timeseries.TsPeriod;
import jdplus.toolkit.desktop.plugin.components.JTsGrowthChart;
import org.junit.jupiter.api.Test;

class TsGrowthChartUITest {

    @Test
    void copyGrowthDataUsesSelectionOrAll() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            JTsGrowthChart component = new JTsGrowthChart();
            double[] values = new double[48];
            for (int i = 0; i < values.length; i++) {
                values[i] = 100 + i;
            }
            TsData early = TsData.ofInternal(TsPeriod.parse("2010-01/P1M"), values);
            TsData late = TsData.ofInternal(TsPeriod.parse("2011-01/P1M"), values);
            component.setLastYears(2);
            component.setTsCollection(TsCollection.of(List.of(
                    Ts.builder().name("First").data(early).build(),
                    Ts.builder().name("Second").data(early).build(),
                    Ts.builder().name("Third").data(late).build())));

            List<Ts> expected = component.computeGrowthData();
            TsCollection all = TsGrowthChartCommands.growthDataToCopy(component);
            assertThat(all.stream().map(Ts::getName)).containsExactly("First", "Second", "Third");

            component.getTsSelectionModel().addSelectionInterval(0, 0);
            component.getTsSelectionModel().addSelectionInterval(2, 2);
            TsCollection selected = TsGrowthChartCommands.growthDataToCopy(component);
            assertThat(selected.stream().map(Ts::getName)).containsExactly("First", "Third");
            assertThat(selected.get(0).getData()).isEqualTo(expected.get(0).getData());
            assertThat(selected.get(1).getData()).isEqualTo(expected.get(2).getData());

            component.getTsSelectionModel().clearSelection();
            assertThat(TsGrowthChartCommands.growthDataToCopy(component).stream()
                            .map(Ts::getName))
                    .containsExactly("First", "Second", "Third");
        });
    }

    @Test
    void copyGrowthDataIsAvailableWithoutSelection() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            JTsGrowthChart component = new JTsGrowthChart();
            JTimeSeriesChart chart =
                    (JTimeSeriesChart) ((BorderLayout) component.getLayout()).getLayoutComponent(BorderLayout.CENTER);
            JMenuItem copy = Arrays.stream(chart.getComponentPopupMenu().getComponents())
                    .filter(JMenuItem.class::isInstance)
                    .map(JMenuItem.class::cast)
                    .filter(item -> "Copy growth data".equals(item.getText()))
                    .findFirst()
                    .orElseThrow();

            assertThat(copy.isVisible()).isFalse();
            Ts series = Ts.builder()
                    .name("Series")
                    .data(TsData.ofInternal(TsPeriod.parse("2010-01/P1M"), new double[] {100, 110, 120}))
                    .build();
            component.setTsCollection(TsCollection.of(List.of(series)));
            assertThat(component.getTsSelectionModel().isSelectionEmpty()).isTrue();
            assertThat(copy.isEnabled()).isTrue();
            assertThat(copy.isVisible()).isTrue();

            component.getTsSelectionModel().setSelectionInterval(0, 0);
            component.getTsSelectionModel().clearSelection();
            assertThat(copy.isVisible()).isTrue();

            component.setTsCollection(TsCollection.EMPTY);
            assertThat(copy.isEnabled()).isFalse();
            assertThat(copy.isVisible()).isFalse();
        });
    }

    @Test
    void tooltipUsesDisplayedGrowthData() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        SwingUtilities.invokeAndWait(() -> {
            JTsGrowthChart component = new JTsGrowthChart();
            JTimeSeriesChart chart =
                    (JTimeSeriesChart) ((BorderLayout) component.getLayout()).getLayoutComponent(BorderLayout.CENTER);

            double[] values = new double[48];
            for (int i = 0; i < values.length; i++) {
                values[i] = 100 + i * i;
            }
            Ts series = Ts.builder()
                    .name("Series")
                    .data(TsData.ofInternal(TsPeriod.parse("2010-01/P1M"), values))
                    .build();
            Ts second = Ts.builder()
                    .name("Second")
                    .data(TsData.ofInternal(TsPeriod.parse("2011-01/P1M"), values))
                    .build();
            component.setLastYears(2);
            component.setTsCollection(TsCollection.of(List.of(series, second)));

            assertTooltipMatchesGrowth(component, chart);
            assertThat(chart.getObsFormatter().apply(0, 0))
                    .isNotEqualTo(series.getData().get(0).toShortString());

            component.setGrowthKind(JTsGrowthChart.GrowthKind.PreviousYear);
            assertTooltipMatchesGrowth(component, chart);

            component.setLastYears(1);
            assertTooltipMatchesGrowth(component, chart);

            component.setTsCollection(TsCollection.of(List.of(Ts.builder()
                    .name("Replacement")
                    .data(TsData.ofInternal(TsPeriod.parse("2015-01/P1M"), values))
                    .build())));
            assertTooltipMatchesGrowth(component, chart);
        });
    }

    private static void assertTooltipMatchesGrowth(JTsGrowthChart component, JTimeSeriesChart chart) {
        List<Ts> growthData = component.computeGrowthData();
        for (int series = 0; series < growthData.size(); series++) {
            TsData growth = growthData.get(series).getData();
            assertThat(chart.getDataset().getItemCount(series)).isEqualTo(growth.length());
            assertThat(chart.getObsFormatter().apply(series, 0))
                    .isEqualTo(growth.get(0).toShortString());
            assertThat(chart.getObsFormatter().apply(series, growth.length() - 1))
                    .isEqualTo(growth.get(growth.length() - 1).toShortString());
        }
    }
}

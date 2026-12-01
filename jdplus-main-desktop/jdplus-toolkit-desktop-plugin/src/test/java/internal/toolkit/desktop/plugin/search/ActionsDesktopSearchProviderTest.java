package internal.toolkit.desktop.plugin.search;

import static org.assertj.core.api.Assertions.assertThat;

import ec.util.completion.ExtAutoCompletionSource;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import jdplus.toolkit.desktop.plugin.search.DesktopSearchResult;
import jdplus.toolkit.desktop.plugin.search.DesktopSearchResults;
import org.junit.jupiter.api.Test;
import org.openide.filesystems.FileObject;
import org.openide.filesystems.FileUtil;
import org.openide.util.ContextAwareAction;
import org.openide.util.Lookup;
import org.openide.util.Mutex;
import org.openide.util.actions.Presenter;

class ActionsDesktopSearchProviderTest {

    @Test
    void matchesNamesPathsKeywordsAndSpellingVariants() {
        assertThat(matches("TramoSeats", "Statistical methods > Seasonal Adjustment", null, "seasonal adjustment"))
                .isTrue();
        assertThat(matches("TramoSeats", "Statistical methods", null, "tramo-seats"))
                .isTrue();
        assertThat(matches("X13", "Statistical methods", null, "X-13")).isTrue();
        assertThat(matches("Time Series Chart", "Tools > Container", "plot graph", "graph"))
                .isTrue();
        assertThat(matches("Time Series Chart", "Tools > Container", "plot graph", "unknown"))
                .isFalse();
        assertThat(matches("Time Series Chart", "Tools > Container", null, "---"))
                .isFalse();
    }

    @Test
    void excludesSubmenusButKeepsOrdinaryMenuPresenters() {
        assertThat(ActionsDesktopSearchProvider.isSubmenu(new MenuAction(new JMenu("Recent"))))
                .isTrue();
        assertThat(ActionsDesktopSearchProvider.isSubmenu(new MenuAction(new JMenuItem("Open"))))
                .isFalse();
        assertThat(ActionsDesktopSearchProvider.isSubmenu(new AbstractAction("Open") {
                    @Override
                    public void actionPerformed(ActionEvent event) {}
                }))
                .isFalse();
    }

    @Test
    void searchesMenuMetadataAndRechecksContextOnExecution() throws IOException {
        FileObject folder = FileUtil.createFolder(FileUtil.getConfigRoot(), "Menu/SearchTest" + UUID.randomUUID());
        AtomicBoolean enabled = new AtomicBoolean(false);
        AtomicInteger performed = new AtomicInteger();
        try {
            FileObject actionFile = folder.createData("context.instance");
            actionFile.setAttribute("instanceCreate", new ContextAction(enabled, performed));
            actionFile.setAttribute("searchKeywords", "unique keyword");

            List<DesktopSearchResult> matches = search("unique keyword", 10);
            assertThat(matches).hasSize(1);
            DesktopSearchResult result = matches.getFirst();
            assertThat(result.displayName()).isEqualTo("Contextual test action");
            assertThat(result.detail()).contains("Unavailable in the current context");

            Mutex.EVENT.readAccess((Mutex.Action<Void>) () -> {
                result.action().run();
                return null;
            });
            assertThat(performed).hasValue(0);
            enabled.set(true);
            Mutex.EVENT.readAccess((Mutex.Action<Void>) () -> {
                result.action().run();
                return null;
            });
            assertThat(performed).hasValue(1);
        } finally {
            folder.delete();
        }
    }

    @Test
    void returnsNameMatchesBeforePathMatchesWhenResultsAreLimited() throws IOException {
        FileObject folder = FileUtil.createFolder(FileUtil.getConfigRoot(), "Menu/Quasar" + UUID.randomUUID());
        try {
            FileObject pathMatch = folder.createData("a.instance");
            pathMatch.setAttribute("instanceCreate", new AbstractAction("Ordinary") {
                @Override
                public void actionPerformed(ActionEvent event) {}
            });
            FileObject nameMatch = folder.createData("b.instance");
            nameMatch.setAttribute("instanceCreate", new AbstractAction("Quasar") {
                @Override
                public void actionPerformed(ActionEvent event) {}
            });

            assertThat(search("quasar", 1))
                    .extracting(DesktopSearchResult::displayName)
                    .containsExactly("Quasar");
        } finally {
            folder.delete();
        }
    }

    @Test
    void searchesConfiguredMenuAliases() {
        assertThat(search("graph", 100))
                .extracting(DesktopSearchResult::displayName)
                .contains("Time Series Chart");
    }

    @Test
    void searchesEveryMenuPathWithoutDuplicatingActions() throws IOException {
        FileObject folder = FileUtil.createFolder(FileUtil.getConfigRoot(), "Menu/SearchPaths" + UUID.randomUUID());
        try {
            Action action = new AbstractAction("Shared Action") {
                @Override
                public void actionPerformed(ActionEvent event) {}
            };
            FileObject first = FileUtil.createFolder(folder, "FirstPath").createData("shared.instance");
            FileObject second = FileUtil.createFolder(folder, "SecondPath").createData("shared.instance");
            first.setAttribute("instanceCreate", action);
            second.setAttribute("instanceCreate", action);

            assertThat(search("SecondPath", 10))
                    .extracting(DesktopSearchResult::displayName)
                    .containsExactly("Shared Action");
            assertThat(search("Shared Action", 10))
                    .extracting(DesktopSearchResult::displayName)
                    .containsExactly("Shared Action");
        } finally {
            folder.delete();
        }
    }

    @Test
    void continuesWhenAMenuActionCannotBeInspected() throws IOException {
        FileObject folder = FileUtil.createFolder(FileUtil.getConfigRoot(), "Menu/SearchBroken" + UUID.randomUUID());
        try {
            FileObject broken = folder.createData("broken.instance");
            broken.setAttribute("instanceCreate", new AbstractAction("Broken") {
                @Override
                public boolean isEnabled() {
                    throw new IllegalStateException("Cannot inspect action");
                }

                @Override
                public void actionPerformed(ActionEvent event) {}
            });
            FileObject working = folder.createData("working.instance");
            working.setAttribute("instanceCreate", new AbstractAction("Working action") {
                @Override
                public void actionPerformed(ActionEvent event) {}
            });

            assertThat(search("Working action", 10))
                    .extracting(DesktopSearchResult::displayName)
                    .containsExactly("Working action");
        } finally {
            folder.delete();
        }
    }

    private static List<DesktopSearchResult> search(String query, int limit) {
        List<DesktopSearchResult> matches = new ArrayList<>();
        new ActionsDesktopSearchProvider().search(query, new DesktopSearchResults() {
            @Override
            public boolean isObsolete() {
                return false;
            }

            @Override
            public boolean addResult(DesktopSearchResult result) {
                matches.add(result);
                return matches.size() < limit;
            }
        });
        return matches;
    }

    private static boolean matches(String name, String path, String keywords, String query) {
        return ActionsDesktopSearchProvider.matches(
                name,
                path,
                keywords,
                ExtAutoCompletionSource.basicFilter(query),
                ActionsDesktopSearchProvider.normalize(query));
    }

    private static final class MenuAction extends AbstractAction implements Presenter.Menu {

        private final JMenuItem presenter;

        private MenuAction(JMenuItem presenter) {
            this.presenter = presenter;
        }

        @Override
        public JMenuItem getMenuPresenter() {
            return presenter;
        }

        @Override
        public void actionPerformed(ActionEvent event) {}
    }

    private static final class ContextAction extends AbstractAction implements ContextAwareAction {

        private final AtomicBoolean enabled;
        private final AtomicInteger performed;

        private ContextAction(AtomicBoolean enabled, AtomicInteger performed) {
            super("Context test action");
            this.enabled = enabled;
            this.performed = performed;
        }

        @Override
        public Action createContextAwareInstance(Lookup actionContext) {
            return new AbstractAction("Contextual test action") {
                @Override
                public boolean isEnabled() {
                    return ContextAction.this.enabled.get();
                }

                @Override
                public void actionPerformed(ActionEvent event) {
                    performed.incrementAndGet();
                }
            };
        }

        @Override
        public void actionPerformed(ActionEvent event) {
            throw new AssertionError("Expected the context-aware action");
        }
    }
}

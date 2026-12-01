package jdplus.main.desktop.bin;

import java.util.logging.Level;
import junit.framework.Test;
import org.netbeans.jellytools.MainWindowOperator;
import org.netbeans.jellytools.NbDialogOperator;
import org.netbeans.jellytools.TopComponentOperator;
import org.netbeans.jellytools.actions.Action;
import org.netbeans.jellytools.actions.ActionNoBlock;
import org.netbeans.jemmy.EventTool;
import org.netbeans.jemmy.operators.JListOperator;
import org.netbeans.jemmy.operators.JTextFieldOperator;
import org.netbeans.junit.NbModuleSuite;
import org.netbeans.junit.NbTestCase;

/**
 * @author Christiane.Hofer@bundesbank.de
 */
public class ApplicationScenario extends NbTestCase {

    public static Test suite() {
        return NbModuleSuite.createConfiguration(ApplicationScenario.class)
                .gui(true)
                .failOnMessage(Level.SEVERE)
                .failOnException(Level.SEVERE)
                .clusters(".*")
                .enableModules("org.netbeans.modules.jellytools.platform")
                .suite();
    }

    public ApplicationScenario(String name) {
        super(name);
    }

    public void testApplication() {
        // pass if there are merely no warnings/exceptions
        // Invoked through the API since the menu item is moved to the native application menu on macOS
        new ActionNoBlock(null, null, "org.netbeans.core.actions.AboutAction").performAPI();
        new NbDialogOperator("About").closeByButton();
    }

    public void testActionSearch() {
        MainWindowOperator.getDefault().activate();
        new EventTool().waitNoEvent(500);
        // Avoid native-menu activation and focus changes on macOS.
        new Action(null, null, "Actions/Tools/internal-toolkit-desktop-plugin-search-SearchEverywhereAction.instance")
                .performAPI();
        NbDialogOperator search = new NbDialogOperator("Search Everywhere");
        JTextFieldOperator query = new JTextFieldOperator(search);
        JListOperator results = new JListOperator(search);
        query.setText("x-13");
        results.waitItem("X13", 1);
        query.setText("graph");
        results.waitItem("Time Series Chart", 1);
        results.clickOnItem(1, 2);
        new TopComponentOperator("Chart").close();
    }
}

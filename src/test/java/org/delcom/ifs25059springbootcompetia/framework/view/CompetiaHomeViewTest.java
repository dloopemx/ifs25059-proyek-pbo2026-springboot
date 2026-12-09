package org.delcom.ifs25059springbootcompetia.framework.view;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.html.IFrame;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CompetiaHomeViewTest {
    @BeforeEach void setUp() { MockVaadin.setup(); }
    @AfterEach void tearDown() { MockVaadin.tearDown(); }
    @Test void rootViewEmbedsExistingReactClientInVaadin() {
        CompetiaHomeView view = new CompetiaHomeView();
        IFrame frame = view.getChildren().filter(IFrame.class::isInstance).map(IFrame.class::cast).findFirst().orElseThrow();
        assertEquals("/app/index.html", frame.getSrc());
        assertEquals("100%", frame.getWidth());
        assertEquals("100%", frame.getHeight());
    }
}

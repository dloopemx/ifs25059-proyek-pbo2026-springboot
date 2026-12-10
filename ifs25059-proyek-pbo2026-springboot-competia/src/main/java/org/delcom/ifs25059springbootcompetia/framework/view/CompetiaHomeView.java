package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Vaadin entry point that hosts the existing React client without changing its UX. */
@Route("")
@PageTitle("COMPETIA — AI Competition Recommendation System")
public class CompetiaHomeView extends Div {
    public CompetiaHomeView() {
        setSizeFull();
        getStyle().set("margin", "0");
        getStyle().set("padding", "0");
        getStyle().set("overflow", "hidden");
        IFrame app = new IFrame("/app/index.html");
        app.setWidth("100%");
        app.setHeight("100%");
        app.getElement().setAttribute("title", "COMPETIA application");
        app.getElement().setAttribute("loading", "eager");
        app.getElement().getStyle().set("border", "0");
        app.getElement().getStyle().set("display", "block");
        app.getElement().getStyle().set("min-height", "100vh");
        add(app);
    }
}

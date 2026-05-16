package com.example.reports.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.card.Card;
import com.vaadin.flow.component.card.CardVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route("")
@PageTitle("Reports")
public final class ReportsView extends VerticalLayout {

    private record CardSpec(String image, String title, String subtitle, boolean unread) {}

    private static final List<CardSpec> CARDS = List.of(
            new CardSpec("card-1.png", "Deutschland", "March 2026", true),
            new CardSpec("card-2.png", "Czechia", "March 2026", true),
            new CardSpec("card-3.png", "Sweden", "March 2026", false),
            new CardSpec("card-4.png", "Austria", "March 2026", false),
            new CardSpec("card-5.png", "Finland", "March 2026", false),
            new CardSpec("card-1.png", "Deutschland", "February 2026", false),
            new CardSpec("card-2.png", "Czechia", "February 2026", false),
            new CardSpec("card-6.png", "Norway", "February 2026", false),
            new CardSpec("card-3.png", "Sweden", "February 2026", false),
            new CardSpec("card-4.png", "Austria", "February 2026", false),
            new CardSpec("card-5.png", "Finland", "February 2026", false));

    ReportsView() {
        addClassName("reports-view");
        setPadding(false);
        setSpacing(false);
        setSizeFull();

        add(buildHeader(), buildToolbar(), buildBody());
    }

    private Component buildHeader() {
        var header = new HorizontalLayout(new H1("Reports"));
        header.addClassName("reports-header");
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setPadding(false);
        return header;
    }

    private Component buildToolbar() {
        var kpis = new HorizontalLayout(
                kpi("2026 average sales", "168 640 €"),
                kpiSeparator(),
                kpi("March 2026 sales", "174 610 €"),
                kpiSeparator(),
                kpi("February 2026 sales", "127 080 €"));
        kpis.addClassName("reports-kpis");
        kpis.setSpacing(false);
        kpis.setPadding(false);
        kpis.setAlignItems(FlexComponent.Alignment.STRETCH);

        var newReport = new Button("New report",
                new SvgIcon("images/reports/icon-plus.svg"));
        newReport.addClassName("acme-btn");
        newReport.addClassName("reports-actions");

        var toolbar = new HorizontalLayout(kpis, newReport);
        toolbar.addClassName("reports-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setPadding(false);
        toolbar.setSpacing(false);
        return toolbar;
    }

    private Component kpi(String label, String value) {
        var lab = new Span(label);
        lab.addClassName("kpi-label");
        var val = new Span(value);
        val.addClassName("kpi-value");
        var tile = new VerticalLayout(lab, val);
        tile.addClassName("kpi-tile");
        tile.setPadding(false);
        tile.setSpacing(false);
        return tile;
    }

    private Component kpiSeparator() {
        var line = new Div();
        line.addClassName("kpi-separator");
        return line;
    }

    private Component buildBody() {
        var body = new HorizontalLayout(buildFilters(), buildCardsGrid());
        body.addClassName("reports-body");
        body.setSpacing(false);
        body.setPadding(false);
        body.setAlignItems(FlexComponent.Alignment.START);
        body.setWidthFull();
        return body;
    }

    private Component buildFilters() {
        var heading = new H3("Filters");
        heading.addClassName("filters-heading");

        var search = new TextField("Free search");
        search.addClassName("filters-field");

        var regions = new MultiSelectComboBox<String>("Regions");
        regions.setItems("Nordics", "Central Europe", "Southern Europe", "Asia");
        regions.setValue(java.util.Set.of("Nordics", "Central Europe"));
        regions.addClassName("filters-field");

        var dateRange = buildDateRange();

        var filters = new VerticalLayout(heading, search, regions, dateRange);
        filters.addClassName("reports-filters");
        filters.setSpacing(false);
        filters.setPadding(false);
        return filters;
    }

    private Component buildDateRange() {
        var label = new Span("Date range");
        label.addClassName("date-range-label");

        var from = new DatePicker();
        from.setPlaceholder("From");
        from.addClassName("date-range-field");
        var dash = new Span("-");
        dash.addClassName("date-range-dash");
        var to = new DatePicker();
        to.setPlaceholder("To");
        to.addClassName("date-range-field");

        var row = new HorizontalLayout(from, dash, to);
        row.addClassName("date-range-row");
        row.setSpacing(false);
        row.setPadding(false);
        row.setAlignItems(FlexComponent.Alignment.CENTER);

        var wrapper = new VerticalLayout(label, row);
        wrapper.addClassName("date-range-wrapper");
        wrapper.addClassName("filters-field");
        wrapper.setSpacing(false);
        wrapper.setPadding(false);
        return wrapper;
    }

    private Component buildCardsGrid() {
        var grid = new Div();
        grid.addClassName("reports-cards");
        CARDS.forEach(spec -> grid.add(buildCard(spec)));
        return grid;
    }

    private Component buildCard(CardSpec spec) {
        var card = new Card();
        card.addClassName("report-card");
        card.addThemeVariants(CardVariant.COVER_MEDIA);

        var image = new Image("images/reports/" + spec.image(), spec.title());
        image.addClassName("report-card-image");
        card.setMedia(image);

        var title = new Div(spec.title());
        title.addClassName("report-card-title");
        card.setTitle(title);

        var subtitle = new Div(spec.subtitle());
        subtitle.addClassName("report-card-subtitle");
        card.setSubtitle(subtitle);

        if (spec.unread()) {
            var badge = new Span("Unread");
            badge.addClassName("report-card-badge");
            card.setHeaderSuffix(badge);
        }
        return card;
    }
}

package com.example.employees.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.masterdetaillayout.MasterDetailLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.util.List;

@Route("employees")
@PageTitle("Employee List")
public final class EmployeeListView extends VerticalLayout {

    private record Employee(String name, String department, String jobTitle, LocalDate startDate, String status) {}

    private static final List<Employee> EMPLOYEES = List.of(
            new Employee("Henry Thompson", "Marketing", "Content strategist", LocalDate.of(2021, 3, 12), "Active"),
            new Employee("Liam Johnson", "Deliveries", "Logistics handler", LocalDate.of(2022, 4, 5), "Active"),
            new Employee("Justin Smith", "Deliveries", "Logistics handler", LocalDate.of(2020, 6, 30), "Active"),
            new Employee("Jordan Brown", "Finance", "Accountant", LocalDate.of(2023, 8, 15), "Active"),
            new Employee("Jacob Williams", "HR", "Recruiter", LocalDate.of(2024, 1, 1), "Active"),
            new Employee("Robert Davis", "Deliveries", "Logistics handler", LocalDate.of(2020, 2, 29), "Inactive"),
            new Employee("Maya Garcia", "Deliveries", "Logistics handler", LocalDate.of(2021, 11, 11), "Active"),
            new Employee("Andrew Martinez", "Deliveries", "Logistics handler", LocalDate.of(2022, 12, 25), "On leave"),
            new Employee("Samantha Rodriguez", "Marketing", "Marketing lead", LocalDate.of(2023, 7, 4), "Active"),
            new Employee("Angel Wilson", "Deliveries", "Logistics handler", LocalDate.of(2021, 9, 9), "Active"),
            new Employee("Henry Thompson", "Deliveries", "Logistics handler", LocalDate.of(2021, 3, 12), "Active"),
            new Employee("Liam Johnson", "Finance", "CFO", LocalDate.of(2022, 4, 5), "Active"),
            new Employee("Justin Smith", "Deliveries", "Logistics handler", LocalDate.of(2020, 6, 30), "Inactive"),
            new Employee("Jordan Brown", "Deliveries", "Logistics handler", LocalDate.of(2023, 8, 15), "Active"),
            new Employee("Jacob Williams", "Deliveries", "Logistics handler", LocalDate.of(2024, 1, 1), "Active"),
            new Employee("Robert Davis", "Marketing", "Content strategist", LocalDate.of(2020, 2, 29), "Active"),
            new Employee("Maya Garcia", "Deliveries", "Logistics handler", LocalDate.of(2021, 11, 11), "On leave"),
            new Employee("Andrew Martinez", "Deliveries", "Logistics handler", LocalDate.of(2022, 12, 25), "Active"),
            new Employee("Samantha Rodriguez", "Finance", "Finance mager", LocalDate.of(2023, 7, 4), "Active"));

    EmployeeListView() {
        addClassName("employees-view");
        setPadding(false);
        setSpacing(false);
        setSizeFull();

        add(buildHeader(), buildToolbar(), buildMasterDetail());
    }

    private Component buildHeader() {
        var listTab = new Tab("Employee List");
        var orgTab = new Tab("Organization Chart");
        var tabs = new Tabs(listTab, orgTab);
        tabs.setSelectedTab(listTab);

        var wrapper = new Div(tabs);
        wrapper.addClassName("employees-header");
        return wrapper;
    }

    private Component buildToolbar() {
        var kpis = new HorizontalLayout(
                kpi("Total employees", "246", "+14", " this year", true),
                kpiSeparator(),
                kpi("Logistics employees", "192", "78%", " of all", false));
        kpis.addClassName("employees-kpis");
        kpis.setSpacing(false);
        kpis.setPadding(false);
        kpis.setAlignItems(FlexComponent.Alignment.STRETCH);

        var exportBtn = new Button("Export",
                new SvgIcon("images/employees/icon-export.svg"));
        exportBtn.addClassName("acme-btn");
        exportBtn.addClassName("employees-btn-export");

        var addBtn = new Button("Add employee",
                new SvgIcon("images/reports/icon-plus.svg"));
        addBtn.addClassName("acme-btn-primary");
        addBtn.addClassName("employees-btn-add");
        addBtn.addThemeVariants(ButtonVariant.PRIMARY);

        var actions = new HorizontalLayout(exportBtn, addBtn);
        actions.addClassName("employees-actions");
        actions.setSpacing(false);
        actions.setPadding(false);
        actions.setAlignItems(FlexComponent.Alignment.CENTER);

        var toolbar = new HorizontalLayout(kpis, actions);
        toolbar.addClassName("employees-toolbar");
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        toolbar.setAlignItems(FlexComponent.Alignment.CENTER);
        toolbar.setPadding(false);
        toolbar.setSpacing(false);
        return toolbar;
    }

    private Component kpi(String label, String value, String trend, String trendSuffix, boolean trendIsSuccess) {
        var lab = new Span(label);
        lab.addClassName("kpi-label");
        var val = new Span(value);
        val.addClassName("kpi-value");

        var trendSpan = new Span(trend);
        trendSpan.addClassName(trendIsSuccess ? "kpi-trend-success" : "kpi-trend-muted");
        var suffix = new Span(trendSuffix);
        suffix.addClassName("kpi-trend-suffix");
        var foot = new Span(trendSpan, suffix);
        foot.addClassName("kpi-foot");

        var tile = new VerticalLayout(lab, val, foot);
        tile.addClassName("kpi-tile");
        tile.addClassName("kpi-tile-tall");
        tile.setPadding(false);
        tile.setSpacing(false);
        return tile;
    }

    private Component kpiSeparator() {
        var line = new Div();
        line.addClassName("kpi-separator");
        return line;
    }

    private Component buildMasterDetail() {
        var grid = buildGrid();
        var detail = buildEmployeeForm();

        var mdl = new MasterDetailLayout();
        mdl.addClassName("employees-mdl");
        mdl.setMaster(grid);
        mdl.setDetail(detail);
        mdl.setDetailSize("584px");
        mdl.setMasterMinSize("200px");
        return mdl;
    }

    private Grid<Employee> buildGrid() {
        var grid = new Grid<>(Employee.class, false);
        grid.addClassName("employees-grid");
        grid.addColumn(Employee::name).setHeader("Name").setFlexGrow(1);
        grid.addColumn(Employee::department).setHeader("Department").setFlexGrow(1);
        grid.addColumn(Employee::jobTitle).setHeader("Job title").setFlexGrow(1);
        grid.addColumn(e -> e.startDate().format(java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy")))
                .setHeader("Start date").setFlexGrow(1);
        grid.addComponentColumn(e -> {
            var badge = new Span(e.status());
            badge.getElement().getThemeList().add("badge");
            if ("Active".equals(e.status())) {
                badge.getElement().getThemeList().add("success");
            } else if ("Inactive".equals(e.status())) {
                badge.getElement().getThemeList().add("error");
            }
            badge.addClassName("status-badge");
            badge.addClassName("status-badge-" + e.status().toLowerCase().replace(' ', '-'));
            return badge;
        }).setHeader("Status").setFlexGrow(0).setWidth("110px");
        grid.setItems(EMPLOYEES);
        grid.setSelectionMode(Grid.SelectionMode.SINGLE);
        grid.select(EMPLOYEES.get(1));
        return grid;
    }

    private Component buildEmployeeForm() {
        var name = new H2("Liam Johnson");
        name.addClassName("employee-name");
        var tenure = new Span("4 years 3 months in service");
        tenure.addClassName("employee-tenure");
        var nameWrap = new VerticalLayout(name, tenure);
        nameWrap.addClassName("employee-name-wrap");
        nameWrap.setSpacing(false);
        nameWrap.setPadding(false);

        var tasksBadge = new Span("13 assigned tasks");
        tasksBadge.addClassName("employee-tasks-badge");

        var formHeader = new HorizontalLayout(nameWrap, tasksBadge);
        formHeader.addClassName("employee-form-header");
        formHeader.setAlignItems(FlexComponent.Alignment.CENTER);
        formHeader.setSpacing(false);
        formHeader.setPadding(false);

        var firstName = new TextField("First name");
        firstName.setValue("Liam");
        firstName.addClassName("employee-field-half");

        var lastName = new TextField("Last name");
        lastName.setValue("Johnson");
        lastName.addClassName("employee-field-half");

        var nameRow = new HorizontalLayout(firstName, lastName);
        nameRow.addClassName("employee-form-row");
        nameRow.setWidthFull();
        nameRow.setSpacing(false);
        nameRow.setPadding(false);

        var phone = new TextField("Phone");
        phone.setValue("+91 555 1213 456");
        phone.addClassName("employee-field-full");

        var email = new EmailField("Email");
        email.setValue("liam.johnson@example.com");
        email.addClassName("employee-field-full");

        var dob = new DatePicker("Date of Birth");
        dob.setValue(LocalDate.of(1972, 6, 22));
        dob.setLocale(java.util.Locale.UK);
        dob.addClassName("employee-field-dob");

        var primaryFields = new VerticalLayout(nameRow, phone, email, dob);
        primaryFields.addClassName("employee-form-fields");
        primaryFields.setSpacing(false);
        primaryFields.setPadding(false);

        var roleHeader = new H3("Role");
        roleHeader.addClassName("employee-role-heading");

        var department = new ComboBox<String>("Department");
        department.setItems("Deliveries", "Marketing", "Finance", "HR");
        department.setValue("Deliveries");
        department.addClassName("employee-field-half");

        var jobTitle = new ComboBox<String>("Job title");
        jobTitle.setItems("Logistics handler", "Content strategist", "Accountant", "Recruiter", "Marketing lead", "CFO", "Finance mager");
        jobTitle.setValue("Logistics handler");
        jobTitle.addClassName("employee-field-half");

        var roleRow = new HorizontalLayout(department, jobTitle);
        roleRow.addClassName("employee-form-row");
        roleRow.setWidthFull();
        roleRow.setSpacing(false);
        roleRow.setPadding(false);

        var status = new RadioButtonGroup<String>();
        status.setLabel("Status");
        status.setItems("Active", "On leave", "Inactive");
        status.setValue("Active");
        status.addClassName("employee-status");

        var roleSection = new VerticalLayout(roleHeader, roleRow, status);
        roleSection.addClassName("employee-role-section");
        roleSection.setSpacing(false);
        roleSection.setPadding(false);

        var content = new VerticalLayout(formHeader, primaryFields, roleSection);
        content.addClassName("employee-form-content");
        content.setSpacing(false);
        content.setPadding(false);

        var remove = new Button("Remove");
        remove.addClassName("acme-btn");

        var cancel = new Button("Cancel");
        cancel.addClassName("acme-btn");

        var save = new Button("Save changes");
        save.addClassName("acme-btn-primary");
        save.addThemeVariants(ButtonVariant.PRIMARY);

        var rightActions = new HorizontalLayout(cancel, save);
        rightActions.addClassName("employee-form-right-actions");
        rightActions.setSpacing(false);
        rightActions.setPadding(false);

        var footer = new HorizontalLayout(remove, rightActions);
        footer.addClassName("employee-form-footer");
        footer.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        footer.setAlignItems(FlexComponent.Alignment.CENTER);
        footer.setWidthFull();
        footer.setSpacing(false);
        footer.setPadding(false);

        var form = new VerticalLayout(content, footer);
        form.addClassName("employee-form");
        form.setSpacing(false);
        form.setPadding(false);
        return form;
    }
}

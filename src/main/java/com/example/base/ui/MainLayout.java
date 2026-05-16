package com.example.base.ui;

import com.example.reports.ui.ReportsView;
import com.example.employees.ui.EmployeeListView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.SvgIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;

@Layout
public final class MainLayout extends AppLayout {

    MainLayout() {
        addClassName("acme-app-layout");
        setPrimarySection(Section.DRAWER);
        addToDrawer(buildLogo(), buildNav(), buildUserFooter());
    }

    private Component buildLogo() {
        var leftMark = new Image("images/nav/logo-left.svg", "ACME");
        leftMark.addClassName("acme-logo-mark");
        var rightMark = new Image("images/nav/logo-right.svg", "");
        rightMark.addClassName("acme-logo-letters");

        var logo = new HorizontalLayout(leftMark, rightMark);
        logo.addClassName("acme-logo");
        logo.setSpacing(false);
        logo.setPadding(false);
        logo.setAlignItems(FlexComponent.Alignment.CENTER);
        return logo;
    }

    private Component buildNav() {
        var wrapper = new Div();
        wrapper.addClassName("acme-nav-wrapper");

        wrapper.add(simpleNav(
                navItem("Dashboard", "images/nav/icon-home.svg", "")));

        wrapper.add(labelledNav("Sales",
                navItem("Orders", "images/nav/icon-fact-check.svg", "orders"),
                navItem("Deliveries", "images/nav/icon-delivery-truck.svg", "deliveries"),
                navItem("Reports", "images/nav/icon-finance.svg", ReportsView.class)));

        wrapper.add(labelledNav("Resources",
                navItem("Employees", "images/nav/icon-group.svg", EmployeeListView.class),
                navItem("Utilisation", "images/nav/icon-calendar-month.svg", "utilisation"),
                navItem("Payroll", "images/nav/icon-money-bag.svg", "payroll")));

        wrapper.add(labelledNav("Admin",
                navItem("Access management", "images/nav/icon-key.svg", "access"),
                navItem("Settings", "images/nav/icon-settings.svg", "settings")));

        return wrapper;
    }

    private SideNav simpleNav(SideNavItem... items) {
        var nav = new SideNav();
        for (var i : items) nav.addItem(i);
        return nav;
    }

    private SideNav labelledNav(String label, SideNavItem... items) {
        var nav = new SideNav();
        nav.setLabel(label);
        for (var i : items) nav.addItem(i);
        return nav;
    }

    private SideNavItem navItem(String label, String iconPath, String path) {
        var icon = new SvgIcon(iconPath);
        icon.addClassName("acme-nav-icon");
        return new SideNavItem(label, path, icon);
    }

    private SideNavItem navItem(String label, String iconPath, Class<? extends com.vaadin.flow.component.Component> target) {
        var icon = new SvgIcon(iconPath);
        icon.addClassName("acme-nav-icon");
        return new SideNavItem(label, target, icon);
    }

    private Component buildUserFooter() {
        var avatar = new Span("FL");
        avatar.addClassName("acme-user-avatar");

        var name = new Span("Firstname Lastname");
        name.addClassName("acme-user-name");

        var chevron = new SvgIcon("images/nav/icon-chevron-down.svg");
        chevron.addClassName("acme-user-chevron");

        var footer = new HorizontalLayout(avatar, name, chevron);
        footer.addClassName("acme-user-footer");
        footer.setSpacing(false);
        footer.setPadding(false);
        footer.setAlignItems(FlexComponent.Alignment.CENTER);
        return footer;
    }
}

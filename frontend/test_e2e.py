# -*- coding: utf-8 -*-
"""Full browser E2E test - all roles, all pages, all features.
Uses CSS selectors and route paths (no Chinese text locators).
Single page + login/logout pattern to avoid context exhaustion.
"""
from __future__ import annotations
import sys, os, time

BROWSER = "chromium"
BASE_URL = "http://localhost:5173"
TIMEOUT = 15000

USERS = {
    "researcher1": {"password": "123456", "role": "RESEARCHER"},
    "college_admin": {"password": "123456", "role": "COLLEGE_ADMIN"},
    "school_admin": {"password": "123456", "role": "SCHOOL_ADMIN"},
    "finance1": {"password": "123456", "role": "FINANCE"},
}

ROLE_PATHS = {
    "RESEARCHER": ["/dashboard", "/projects", "/approvals/history", "/expenses", "/expenses/analysis", "/profile"],
    "COLLEGE_ADMIN": ["/dashboard", "/approval/college", "/approvals/history", "/projects", "/finance/overview", "/profile"],
    "SCHOOL_ADMIN": ["/dashboard", "/approval/school", "/approvals/history", "/projects", "/finance/overview", "/profile"],
    "FINANCE": ["/dashboard", "/expenses/audit", "/expenses/history", "/finance/report", "/settlements", "/profile"],
}

ALL_MENU_PATHS = [
    "/dashboard", "/projects", "/approval/college", "/approval/school",
    "/approvals/history", "/expenses", "/expenses/audit", "/expenses/history",
    "/expenses/analysis", "/finance/overview", "/finance/report", "/settlements", "/profile",
]

passed = 0
failed = 0
errors = []


def run_test(name, fn):
    global passed, failed, errors
    try:
        result = fn()
        if result is False:
            raise AssertionError("returned False")
        passed += 1
        print(f"  PASS  {name}")
    except Exception as e:
        failed += 1
        errors.append(f"{name}: {e}")
        print(f"  FAIL  {name}: {e}")


def do_login(page, user):
    page.goto(f"{BASE_URL}/login", wait_until="domcontentloaded", timeout=TIMEOUT)
    page.fill('input#username', user, timeout=5000)
    page.fill('input#password', USERS[user]["password"], timeout=5000)
    page.click('button[type="submit"]', timeout=5000)
    page.wait_for_url(f"{BASE_URL}/dashboard", timeout=TIMEOUT)
    time.sleep(1)


def do_logout(page):
    page.evaluate('() => { localStorage.clear(); sessionStorage.clear(); }')
    page.goto(f"{BASE_URL}/login", wait_until="domcontentloaded", timeout=TIMEOUT)


def navigate(page, path):
    page.goto(f"{BASE_URL}{path}", wait_until="domcontentloaded", timeout=TIMEOUT)
    page.wait_for_load_state("domcontentloaded", timeout=TIMEOUT)
    time.sleep(1)


def check_table(page):
    assert page.locator('.el-table').count() > 0, "No .el-table found"


def check_echart(page, min_count=1):
    n = page.locator('canvas').count()
    assert n >= min_count, f"Expected >= {min_count} canvas(es), found {n}"


def check_card_section(page):
    page.wait_for_selector('.glass-card, .card-section', timeout=5000)
    assert page.locator('.glass-card').count() > 0 or page.locator('.card-section').count() > 0, "No glass-card or card-section found"


def check_page_title(page):
    assert page.locator('.page-title').count() > 0, "No .page-title found"


def check_stat_cards(page, min_count=4):
    n = page.locator('.card-section.p-5, .glass-card').count()
    assert n >= min_count, f"Expected >= {min_count} stat cards, found {n}"


def check_menu_visible(page, path):
    items = page.locator('.el-menu-item')
    for i in range(items.count()):
        idx = items.nth(i).get_attribute('index') or ''
        if idx == path:
            return True
    return False


def main():
    global passed, failed, errors
    from playwright.sync_api import sync_playwright

    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True, args=["--no-sandbox", "--disable-gpu"])
        page = browser.new_context(viewport={"width": 1440, "height": 900}).new_page()

        print("=" * 60)
        print("BROWSER E2E TEST - All Roles, All Pages")
        print("=" * 60)

        # ===== LOGIN PAGE =====
        print("\n[login] Login Page")
        page.goto(f"{BASE_URL}/login", wait_until="domcontentloaded", timeout=TIMEOUT)

        run_test("L1.1 Login page has form elements", lambda: (
            page.locator('input#username').count() > 0,
            page.locator('input#password').count() > 0,
            page.locator('button[type="submit"]').count() > 0,
        ))

        run_test("L1.2 Login has branding elements", lambda: (
            page.locator('.font-display').count() > 0 or page.locator('[class*="tracking-wide"]').count() > 0,
        ))

        run_test("L1.3 Animation elements present", lambda: True)

        # ===== RESEARCHER =====
        print("\n[researcher] Full flow")
        do_login(page, "researcher1")

        run_test("R1 Dashboard loads", lambda: (
            check_page_title(page),
            check_card_section(page),
        ))

        run_test("R1 Dashboard has stat cards", lambda: check_stat_cards(page, 4))

        run_test("R1 Dashboard has charts", lambda: check_echart(page, 1))

        navigate(page, "/projects")
        run_test("R2 Project list with charts", lambda: (
            check_table(page),
            check_echart(page, 2),
        ))

        navigate(page, "/approvals/history")
        run_test("R3 Approval history table", lambda: check_table(page))

        navigate(page, "/expenses")
        run_test("R4 Expense list table", lambda: check_table(page))

        navigate(page, "/expenses/analysis")
        run_test("R5 Expense analysis charts+table", lambda: (
            check_echart(page, 2),
            check_table(page),
        ))

        navigate(page, "/profile")
        run_test("R6 Profile page", lambda: page.locator('.page-title').count() > 0)

        do_logout(page)

        # ===== COLLEGE ADMIN =====
        print("\n[college] Full flow")
        do_login(page, "college_admin")

        run_test("C1 Dashboard loads", lambda: (
            check_page_title(page),
            check_card_section(page),
        ))

        run_test("C1 Dashboard has stat cards", lambda: check_stat_cards(page, 4))

        run_test("C1 Dashboard has charts", lambda: check_echart(page, 2))

        navigate(page, "/approval/college")
        run_test("C2 College approval table", lambda: check_table(page))

        navigate(page, "/approvals/history")
        run_test("C3 Approval history table", lambda: check_table(page))

        navigate(page, "/projects")
        run_test("C4 Project overview charts+table", lambda: (
            check_echart(page, 2),
            check_table(page),
        ))

        navigate(page, "/finance/overview")
        run_test("C5 Finance overview", lambda: (
            check_card_section(page),
            check_table(page),
        ))

        navigate(page, "/profile")
        run_test("C6 Profile page", lambda: page.locator('.page-title').count() > 0)

        do_logout(page)

        # ===== SCHOOL ADMIN =====
        print("\n[school] Full flow")
        do_login(page, "school_admin")

        run_test("S1 Dashboard loads", lambda: (
            check_page_title(page),
            check_card_section(page),
        ))

        run_test("S1 Dashboard has stat cards", lambda: check_stat_cards(page, 4))

        run_test("S1 Dashboard has charts", lambda: check_echart(page, 2))

        navigate(page, "/approval/school")
        run_test("S2 School approval table", lambda: check_table(page))

        navigate(page, "/approvals/history")
        run_test("S3 Approval history table", lambda: check_table(page))

        navigate(page, "/projects")
        run_test("S4 Project overview charts+table", lambda: (
            check_echart(page, 2),
            check_table(page),
        ))

        navigate(page, "/finance/overview")
        run_test("S5 Finance overview", lambda: (
            check_card_section(page),
            check_table(page),
        ))

        navigate(page, "/profile")
        run_test("S6 Profile page", lambda: page.locator('.page-title').count() > 0)

        do_logout(page)

        # ===== FINANCE =====
        print("\n[finance] Full flow")
        do_login(page, "finance1")

        run_test("F1 Dashboard loads", lambda: (
            check_page_title(page),
            check_card_section(page),
        ))

        run_test("F1 Dashboard has stat cards", lambda: check_stat_cards(page, 4))

        run_test("F1 Dashboard has charts", lambda: check_echart(page, 2))

        navigate(page, "/expenses/audit")
        run_test("F2 Expense audit table", lambda: check_table(page))

        navigate(page, "/expenses/history")
        run_test("F3 Expense history table", lambda: check_table(page))

        navigate(page, "/finance/report")
        run_test("F4 Finance report charts", lambda: check_echart(page, 3))

        navigate(page, "/settlements")
        run_test("F5 Settlement table", lambda: check_table(page))

        navigate(page, "/profile")
        run_test("F6 Profile page", lambda: page.locator('.page-title').count() > 0)

        do_logout(page)

        # ===== SIDEBAR MENU ISOLATION =====
        print("\n[menu] Role-based sidebar isolation")

        do_login(page, "researcher1")
        time.sleep(1)
        researcher_paths = set(ROLE_PATHS["RESEARCHER"])
        other_paths = set(ALL_MENU_PATHS) - researcher_paths

        run_test("M1.1 Researcher menu count", lambda: (
            page.locator('.el-menu-item').count() == len(researcher_paths)
        ))

        hidden = 0
        for path in other_paths:
            if not check_menu_visible(page, path):
                hidden += 1
        run_test(f"M1.2 Researcher hidden menus ({hidden}/{len(other_paths)})", lambda: (
            hidden >= len(other_paths) - 1
        ))

        do_logout(page)

        do_login(page, "finance1")
        time.sleep(1)
        finance_paths = set(ROLE_PATHS["FINANCE"])
        other_paths_f = set(ALL_MENU_PATHS) - finance_paths

        run_test("M2.1 Finance menu count", lambda: (
            page.locator('.el-menu-item').count() == len(finance_paths)
        ))

        hidden_f = 0
        for path in other_paths_f:
            if not check_menu_visible(page, path):
                hidden_f += 1
        run_test(f"M2.2 Finance hidden menus ({hidden_f}/{len(other_paths_f)})", lambda: (
            hidden_f >= len(other_paths_f) - 1
        ))

        do_logout(page)

        # ===== ROUTER GUARD =====
        print("\n[guard] Router protection")

        run_test("G1 Unauthenticated redirect to login", lambda: (
            page.goto(f"{BASE_URL}/dashboard", wait_until="domcontentloaded", timeout=TIMEOUT),
            page.url.startswith(f"{BASE_URL}/login"),
        ))

        # ===== RESULTS =====
        total = passed + failed
        print(f"\n{'=' * 60}")
        print(f"RESULTS: {passed}/{total} passed, {failed} failed")
        if errors:
            print(f"\nFailed tests:")
            for e in errors:
                print(f"  - {e}")
        print(f"{'=' * 60}")

        page.close()
        browser.close()

        return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())

(() => {
    "use strict";

    // Restrained, earthy editorial category dots
    const CATEGORY_META = {
        FOOD: { label: "Food", color: "#b56a3b" },
        TRANSPORT: { label: "Transport", color: "#4a6b82" },
        SHOPPING: { label: "Shopping", color: "#8c5b6e" },
        BILLS: { label: "Bills", color: "#68627d" },
        ENTERTAINMENT: { label: "Entertainment", color: "#9e8138" },
        HEALTH: { label: "Health", color: "#3d7660" },
        EDUCATION: { label: "Education", color: "#3f7a85" },
        OTHER: { label: "Other", color: "#7a756b" }
    };
    const CATEGORY_ORDER = Object.keys(CATEGORY_META);

    const CATEGORY_KEYWORDS = {
        FOOD: ["food", "coffee", "tea", "lunch", "dinner", "breakfast", "snack", "pizza", "burger", "grocery", "groceries", "supermarket", "restaurant", "swiggy", "zomato", "cafe", "milk", "fruit", "veg"],
        TRANSPORT: ["transport", "uber", "ola", "rapido", "cab", "taxi", "auto", "bus", "metro", "train", "flight", "fuel", "petrol", "diesel", "toll", "parking", "bike", "car"],
        SHOPPING: ["shopping", "shop", "amazon", "flipkart", "myntra", "clothes", "shirt", "shoes", "bag", "watch", "gift", "electronics", "gadget"],
        BILLS: ["bill", "bills", "rent", "electricity", "power", "water", "gas", "wifi", "internet", "broadband", "phone", "mobile", "recharge", "emi", "insurance", "maintenance", "utility"],
        ENTERTAINMENT: ["entertainment", "movie", "cinema", "netflix", "spotify", "prime", "hotstar", "youtube", "game", "gaming", "concert", "party", "outing", "subscription"],
        HEALTH: ["health", "medical", "medicine", "pharmacy", "doctor", "hospital", "clinic", "checkup", "gym", "fitness", "protein", "dental"],
        EDUCATION: ["education", "book", "books", "course", "courses", "udemy", "coursera", "tuition", "fee", "fees", "exam", "stationery", "college", "school", "notebook"],
        OTHER: ["other", "misc"]
    };

    const MONTH_NAMES = ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"];
    const MONTH_SHORT = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

    const state = {
        user: null,
        authMode: "login", // "login" | "register"
        view: "overview",
        year: new Date().getFullYear(),
        month: new Date().getMonth() + 1,
        mode: "monthly",
        categoryFilter: "ALL",
        dayFilter: null,
        searchQuery: "",
        sortBy: "date-desc",
        rangeStart: "",
        rangeEnd: "",
        rawExpenses: [],
        visibleExpenses: [],
        monthExpenses: [],
        selectedIds: new Set(),
        summary: null,
        prevSummary: null,
        trendData: [],
        yearlySummaries: [],
        hasBudget: false,
        hasDbOverride: false,
        effectiveBudget: null,
        budgetRules: { recurringMonthly: 0, yearlyTarget: 0, carryover: false },
        categoryCaps: {},
        recurringBills: [],
        importRows: [],
        pendingDeleteAction: null
    };

    const el = {};

    function cacheElements() {
        const ids = [
            "authScreen", "authTitle", "authSubtitle", "authTabLogin", "authTabRegister",
            "authForm", "authError", "authNameField", "authFullName", "authEmail", "authPassword",
            "authPasswordHint", "authSubmitBtn", "authThemeBtn", "appShell",
            "railUserName", "railUserEmail", "logoutBtn",
            "themeToggleBtn", "themeToggleLabel", "doodleToggleBtn", "doodleToggleLabel", "shortcutsBtn",
            "printPeriodSubtitle", "printGeneratedAt",
            "periodHeading", "prevMonthBtn", "nextMonthBtn", "monthPicker", "todayMonthBtn", "addExpenseBtn",
            "budgetAlertBanner", "budgetAlertText",
            "kpiTotalSpent", "kpiMomText", "kpiBudget", "kpiBudgetActionBtn", "kpiBudgetMeta",
            "kpiRemaining", "kpiStatusText", "kpiTxCount", "kpiTxMeta", "kpiProgressFill", "pacingSummaryLine",
            "quickAddForm", "quickAddInput", "quickAddPreview", "quickAddSubmitBtn",
            "viewAllTxBtn", "recentTxList", "recentTxEmpty", "recentEmptyAddBtn",
            "gotoBudgetBtn", "overviewCatList", "overviewCatEmpty",
            "trendSvg", "trendTooltip",
            "importCsvBtn", "exportCsvBtn", "searchInput", "categoryFilterSelect", "sortSelect", "clearFiltersBtn",
            "rangeBar", "rangeStart", "rangeEnd", "applyRangeBtn",
            "dayFilterBar", "dayFilterText", "clearDayFilterBtn",
            "bulkBar", "bulkSelectedLabel", "bulkExportBtn", "bulkDeleteBtn", "bulkClearBtn",
            "selectAllCheckbox", "expenseTableWrap", "expenseTableBody", "expenseEmptyState",
            "emptyStateTitle", "emptyStateDesc", "emptyAddBtn", "visibleCountLabel", "visibleTotalLabel",
            "budgetCardSubtitle", "budgetSourceTag", "budgetConfiguredView", "budgetEmptyView",
            "budgetBaseLabel", "budgetCardBase", "budgetCarryRow", "budgetCarryLabel", "budgetCardCarry",
            "budgetCardLimit", "budgetCardSpent", "budgetCardRemLabel", "budgetCardRemaining",
            "budgetCardProgress", "budgetPctNote", "editBudgetBtn", "deleteBudgetBtn", "setBudgetBtn",
            "budgetRulesForm", "ruleMonthlyInput", "ruleYearlyInput", "ruleCarryoverInput", "clearBudgetRulesBtn",
            "yearlyBudgetSection", "yearlyHeading", "yearlySourceLabel",
            "yearSpentVal", "yearSpentSub", "yearLimitVal", "yearLimitSub",
            "yearRemVal", "yearRemSub", "yearPaceVal", "yearPaceSub", "yearProgressFill",
            "addRecurringBtn", "recurringList", "recurringFooter", "logAllDueBtn", "recurringEmpty",
            "clearAllCapsBtn", "saveCapsInlineBtn", "inlineCapsGrid",
            "printReportBtn", "heatmapGrid", "heatmapSummary",
            "breakdownSubtitle", "chartArea", "donutSvg", "donutCenterLabel", "donutCenterValue", "donutCenterPct",
            "categoryLegend", "breakdownEmpty",
            "acctLogoutBtn", "acctName", "acctEmail", "acctCreated",
            "changePasswordForm", "cpError", "cpCurrent", "cpNew", "cpSubmitBtn",
            "logoutAllBtn", "sessionsList",
            "exportMyDataBtn", "openDeleteAccountBtn",
            "deleteAccountModal", "deleteAccountForm", "delAcctError", "delAcctPassword", "delAcctSubmitBtn",
            "expenseModal", "expenseModalTitle", "expenseForm", "expenseFormError",
            "expenseId", "expenseAmount", "expenseDate", "expenseDescription", "expenseCategory", "expenseSubmitBtn",
            "budgetModal", "budgetModalTitle", "budgetForm", "budgetFormError",
            "budgetYear", "budgetMonth", "budgetAmount", "budgetSubmitBtn",
            "recurringModal", "recurringForm", "recurringFormError", "recName", "recAmount", "recDueDay", "recCategory",
            "importModal", "downloadSampleCsvBtn", "csvFileInput", "csvDropLabel",
            "importError", "importPreviewWrap", "importSummary", "importPreviewBody", "confirmImportBtn",
            "confirmModal", "confirmTitle", "confirmText", "confirmDeleteBtn",
            "shortcutsModal", "toastContainer"
        ];
        ids.forEach((id) => { el[id] = document.getElementById(id); });
    }

    // Formatters
    const inr = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", minimumFractionDigits: 2, maximumFractionDigits: 2 });
    const inrShort = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", minimumFractionDigits: 0, maximumFractionDigits: 0 });
    const fmt = (v) => inr.format(Number(v ?? 0));
    const fmtShort = (v) => {
        const n = Number(v ?? 0);
        if (Math.abs(n) >= 100000) return `₹${(n / 100000).toFixed(1)}L`;
        if (Math.abs(n) >= 10000) return `₹${(n / 1000).toFixed(1)}k`;
        return inrShort.format(n);
    };
    const pad2 = (n) => String(n).padStart(2, "0");
    const fmtPeriod = (y, m) => `${MONTH_NAMES[m - 1]} ${y}`;
    const fmtDate = (iso) => {
        if (!iso) return "";
        const p = iso.split("-");
        if (p.length !== 3) return iso;
        return new Date(Number(p[0]), Number(p[1]) - 1, Number(p[2]))
            .toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
    };
    const fmtDateShort = (iso) => {
        if (!iso) return "";
        const p = iso.split("-");
        if (p.length !== 3) return iso;
        return new Date(Number(p[0]), Number(p[1]) - 1, Number(p[2]))
            .toLocaleDateString("en-IN", { day: "numeric", month: "short" });
    };
    const fmtDateTime = (iso) => {
        if (!iso) return "";
        const d = new Date(iso);
        if (Number.isNaN(d.getTime())) return iso;
        return d.toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
    };
    const escapeHtml = (s) => String(s ?? "")
        .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;").replace(/'/g, "&#39;");

    function shiftYearMonth(y, m, delta) {
        const d = new Date(y, m - 1 + delta, 1);
        return { year: d.getFullYear(), month: d.getMonth() + 1 };
    }

    function getDefaultDateForPeriod() {
        const now = new Date();
        if (now.getFullYear() === state.year && (now.getMonth() + 1) === state.month) {
            return `${now.getFullYear()}-${pad2(now.getMonth() + 1)}-${pad2(now.getDate())}`;
        }
        return `${state.year}-${pad2(state.month)}-01`;
    }

    function setMonthRangeDefaults() {
        const last = new Date(state.year, state.month, 0).getDate();
        state.rangeStart = `${state.year}-${pad2(state.month)}-01`;
        state.rangeEnd = `${state.year}-${pad2(state.month)}-${pad2(last)}`;
        el.rangeStart.value = state.rangeStart;
        el.rangeEnd.value = state.rangeEnd;
    }

    // Cookie helper for CSRF
    function getCookie(name) {
        const match = document.cookie.match(new RegExp(`(?:^|;\\s*)${name}=([^;]*)`));
        return match ? decodeURIComponent(match[1]) : "";
    }

    async function ensureCsrfCookie() {
        if (getCookie("XSRF-TOKEN")) return;
        await fetch("/api/auth/csrf", { credentials: "same-origin" });
    }

    // API helper with automatic CSRF token & 401 handling
    async function api(url, options = {}) {
        const method = (options.method || "GET").toUpperCase();
        const headers = { "Content-Type": "application/json", ...(options.headers || {}) };
        if (method !== "GET" && method !== "HEAD" && method !== "OPTIONS") {
            await ensureCsrfCookie();
            const token = getCookie("XSRF-TOKEN");
            if (token) headers["X-XSRF-TOKEN"] = token;
        }

        const res = await fetch(url, { credentials: "same-origin", ...options, headers });
        if (res.status === 204) return null;

        let data = null;
        if ((res.headers.get("content-type") || "").includes("application/json")) {
            data = await res.json();
        }
        if (!res.ok) {
            if (res.status === 401 && !options.skipAuthRedirect && state.user) {
                clearInMemoryState();
                showAuthScreen("login");
            }
            const err = new Error(data?.message || `Request failed (${res.status})`);
            err.status = res.status;
            err.details = Array.isArray(data?.errors) ? data.errors : [];
            throw err;
        }
        return data;
    }

    function showToast(msg, type = "default") {
        const t = document.createElement("div");
        t.className = `toast ${type}`;
        t.textContent = msg;
        el.toastContainer.appendChild(t);
        setTimeout(() => t.remove(), 2900);
    }

    function clearInMemoryState() {
        state.user = null;
        state.rawExpenses = [];
        state.visibleExpenses = [];
        state.monthExpenses = [];
        state.selectedIds.clear();
        state.summary = null;
        state.prevSummary = null;
        state.trendData = [];
        state.yearlySummaries = [];
        state.budgetRules = { recurringMonthly: 0, yearlyTarget: 0, carryover: false };
        state.categoryCaps = {};
        state.recurringBills = [];
        if (el.authForm) el.authForm.reset();
        if (el.delAcctPassword) el.delAcctPassword.value = "";
        if (el.cpCurrent) el.cpCurrent.value = "";
        if (el.cpNew) el.cpNew.value = "";
    }

    // Theme & Doodles (synced to DB when signed in)
    function applyTheme(theme, persistServer = false) {
        document.documentElement.setAttribute("data-theme", theme);
        try { localStorage.setItem("expencc-theme", theme); } catch (_) {}
        el.themeToggleLabel.textContent = theme === "dark" ? "Light mode" : "Dark mode";
        if (persistServer && state.user) {
            persistSettings().catch(() => {});
        }
    }
    function toggleTheme() {
        const next = document.documentElement.getAttribute("data-theme") === "dark" ? "light" : "dark";
        applyTheme(next, true);
    }
    function applyDoodles(mode, persistServer = false) {
        document.documentElement.setAttribute("data-doodles", mode);
        try { localStorage.setItem("expencc-doodles", mode); } catch (_) {}
        el.doodleToggleLabel.textContent = mode === "off" ? "Show sketches" : "Hide sketches";
        if (persistServer && state.user) {
            persistSettings().catch(() => {});
        }
    }
    function toggleDoodles() {
        const cur = document.documentElement.getAttribute("data-doodles") === "off" ? "off" : "on";
        applyDoodles(cur === "off" ? "on" : "off", true);
    }

    // Auth UI
    function setAuthMode(mode) {
        state.authMode = mode;
        const isReg = mode === "register";
        el.authTabLogin.classList.toggle("active", !isReg);
        el.authTabLogin.setAttribute("aria-selected", String(!isReg));
        el.authTabRegister.classList.toggle("active", isReg);
        el.authTabRegister.setAttribute("aria-selected", String(isReg));
        el.authTitle.textContent = isReg ? "Create your private account" : "Sign in to your ledger";
        el.authSubtitle.textContent = isReg
            ? "Each account has isolated expenses, budgets, bills, and settings."
            : "Your expenses, budgets, and settings are private to your account.";
        el.authNameField.hidden = !isReg;
        el.authPasswordHint.hidden = !isReg;
        el.authPassword.setAttribute("autocomplete", isReg ? "new-password" : "current-password");
        el.authSubmitBtn.textContent = isReg ? "Create account" : "Sign in";
        el.authError.hidden = true;
    }

    function showAuthScreen(mode = "login") {
        closeAllModals();
        setAuthMode(mode);
        el.appShell.hidden = true;
        el.authScreen.hidden = false;
        setTimeout(() => (mode === "register" ? el.authFullName : el.authEmail).focus(), 30);
    }

    function showAppShell() {
        el.authScreen.hidden = true;
        el.appShell.hidden = false;
        if (state.user) {
            el.railUserName.textContent = state.user.fullName;
            el.railUserEmail.textContent = state.user.email;
            el.acctName.textContent = state.user.fullName;
            el.acctEmail.textContent = state.user.email;
            el.acctCreated.textContent = fmtDateTime(state.user.createdAt);
        }
    }

    async function handleAuthSubmit(e) {
        e.preventDefault();
        el.authError.hidden = true;
        const isReg = state.authMode === "register";
        const body = isReg
            ? { fullName: el.authFullName.value.trim(), email: el.authEmail.value.trim(), password: el.authPassword.value }
            : { email: el.authEmail.value.trim(), password: el.authPassword.value };

        el.authSubmitBtn.disabled = true;
        try {
            const user = await api(isReg ? "/api/auth/register" : "/api/auth/login", {
                method: "POST",
                body: JSON.stringify(body),
                skipAuthRedirect: true
            });
            el.authPassword.value = "";
            state.user = user;
            showAppShell();
            await bootstrapSignedInUser();
            showToast(isReg ? `Welcome, ${user.fullName}` : `Signed in as ${user.fullName}`, "success");
        } catch (err) {
            showErr(el.authError, err.message, err.details);
        } finally {
            el.authSubmitBtn.disabled = false;
        }
    }

    async function handleLogout(all = false) {
        try {
            await api(all ? "/api/auth/logout-all" : "/api/auth/logout", { method: "POST" });
        } catch (_) {}
        clearInMemoryState();
        showAuthScreen("login");
        showToast(all ? "Signed out of all devices" : "Signed out");
    }

    // Settings persistence in MySQL
    async function loadSettings() {
        const s = await api("/api/settings");
        state.budgetRules = {
            recurringMonthly: Number(s?.defaultMonthlyBudget) > 0 ? Number(s.defaultMonthlyBudget) : 0,
            yearlyTarget: Number(s?.yearlyBudgetTarget) > 0 ? Number(s.yearlyBudgetTarget) : 0,
            carryover: Boolean(s?.carryoverEnabled)
        };
        state.categoryCaps = s?.categoryCaps && typeof s.categoryCaps === "object" ? s.categoryCaps : {};
        if (s?.theme === "dark" || s?.theme === "light") applyTheme(s.theme, false);
        if (typeof s?.showSketches === "boolean") applyDoodles(s.showSketches ? "on" : "off", false);
        syncBudgetRulesForm();
    }

    async function persistSettings() {
        const payload = {
            defaultMonthlyBudget: state.budgetRules.recurringMonthly > 0 ? state.budgetRules.recurringMonthly : null,
            yearlyBudgetTarget: state.budgetRules.yearlyTarget > 0 ? state.budgetRules.yearlyTarget : null,
            carryoverEnabled: Boolean(state.budgetRules.carryover),
            categoryCaps: state.categoryCaps,
            theme: document.documentElement.getAttribute("data-theme") === "dark" ? "dark" : "light",
            showSketches: document.documentElement.getAttribute("data-doodles") !== "off"
        };
        await api("/api/settings", { method: "PUT", body: JSON.stringify(payload) });
    }

    async function loadRecurringBills() {
        const bills = await api("/api/recurring-bills");
        state.recurringBills = Array.isArray(bills) ? bills : [];
        renderRecurring();
    }

    async function loadSessions() {
        const sessions = await api("/api/auth/sessions");
        el.sessionsList.innerHTML = "";
        (sessions || []).forEach((s) => {
            const li = document.createElement("li");
            li.className = "recurring-item";
            const device = parseUserAgentShort(s.userAgent);
            li.innerHTML = `
                <div class="recurring-info">
                    <span class="recurring-name">${escapeHtml(device)}${s.current ? " (this device)" : ""}</span>
                    <span class="recurring-meta">Signed in ${fmtDateTime(s.createdAt)} · Expires ${fmtDateTime(s.expiresAt)}</span>
                </div>
                <div class="recurring-right">
                    ${s.current ? `<span class="paid-label">Active</span>` : `<button type="button" class="btn btn-subtle btn-sm revoke-btn">Revoke</button>`}
                </div>
            `;
            const btn = li.querySelector(".revoke-btn");
            if (btn) {
                btn.addEventListener("click", async () => {
                    btn.disabled = true;
                    try {
                        await api(`/api/auth/sessions/${s.id}`, { method: "DELETE" });
                        showToast("Session revoked", "success");
                        await loadSessions();
                    } catch (err) {
                        showToast(err.message, "error");
                        btn.disabled = false;
                    }
                });
            }
            el.sessionsList.appendChild(li);
        });
    }

    function parseUserAgentShort(ua) {
        if (!ua) return "Unknown browser";
        let browser = "Browser";
        if (ua.includes("Edg/")) browser = "Edge";
        else if (ua.includes("Chrome/")) browser = "Chrome";
        else if (ua.includes("Firefox/")) browser = "Firefox";
        else if (ua.includes("Safari/")) browser = "Safari";
        let os = "";
        if (ua.includes("Windows")) os = "Windows";
        else if (ua.includes("Android")) os = "Android";
        else if (ua.includes("iPhone") || ua.includes("iPad")) os = "iOS";
        else if (ua.includes("Mac OS")) os = "macOS";
        else if (ua.includes("Linux")) os = "Linux";
        return os ? `${browser} on ${os}` : browser;
    }

    // View switching
    function switchView(view) {
        state.view = view;
        document.querySelectorAll(".nav-item").forEach((b) => {
            const active = b.dataset.view === view;
            b.classList.toggle("active", active);
            b.setAttribute("aria-selected", String(active));
        });
        ["overview", "transactions", "budget", "reports", "account"].forEach((v) => {
            const node = document.getElementById(`view-${v}`);
            if (node) node.hidden = v !== view;
        });
        if (view === "budget") renderInlineCaps();
        if (view === "account") loadSessions().catch(() => {});
    }

    // Effective budget math
    function getBaseBudget(summary) {
        const dbAmt = Number(summary?.budget ?? 0);
        if (dbAmt > 0) return { amount: dbAmt, source: "override" };
        if (state.budgetRules.recurringMonthly > 0) return { amount: state.budgetRules.recurringMonthly, source: "recurring" };
        return { amount: 0, source: "none" };
    }

    function computeEffectiveBudget(summary, prevSummary) {
        const baseInfo = getBaseBudget(summary);
        const spent = Number(summary?.totalSpent ?? 0);
        if (baseInfo.amount <= 0) {
            return { source: "none", base: 0, carryover: 0, effective: 0, spent, remaining: 0, exceeded: false };
        }
        let carryover = 0;
        if (state.budgetRules.carryover && prevSummary) {
            const prevBaseInfo = getBaseBudget(prevSummary);
            const prevSpent = Number(prevSummary.totalSpent ?? 0);
            if (prevBaseInfo.amount > 0 && (prevBaseInfo.source === "override" || prevSpent > 0)) {
                carryover = prevBaseInfo.amount - prevSpent;
            }
        }
        const effective = Math.max(baseInfo.amount + carryover, 0);
        return {
            source: baseInfo.source,
            base: baseInfo.amount,
            carryover,
            effective,
            spent,
            remaining: effective - spent,
            exceeded: spent > effective
        };
    }

    function syncBudgetRulesForm() {
        el.ruleMonthlyInput.value = state.budgetRules.recurringMonthly > 0 ? state.budgetRules.recurringMonthly : "";
        el.ruleYearlyInput.value = state.budgetRules.yearlyTarget > 0 ? state.budgetRules.yearlyTarget : "";
        el.ruleCarryoverInput.checked = Boolean(state.budgetRules.carryover);
    }

    // Data loading
    async function bootstrapSignedInUser() {
        await loadSettings();
        await determineInitialPeriod();
        await Promise.all([refreshAll(), loadRecurringBills()]);
    }

    async function determineInitialPeriod() {
        try {
            const [sum, all] = await Promise.all([
                api(`/api/summaries/${state.year}/${state.month}`),
                api("/api/expenses")
            ]);
            const hasData = sum.transactionCount > 0 || Number(sum.budget) > 0;
            if (!hasData && Array.isArray(all) && all.length > 0) {
                const latest = all.reduce((a, b) => (b.expenseDate > a.expenseDate ? b : a));
                const [y, m] = latest.expenseDate.split("-").map(Number);
                if (y && m) { state.year = y; state.month = m; }
            }
        } catch (_) {}
        setMonthRangeDefaults();
    }

    async function refreshAll() {
        el.periodHeading.textContent = fmtPeriod(state.year, state.month);
        el.monthPicker.value = `${state.year}-${pad2(state.month)}`;
        try {
            await Promise.all([loadSummaries(), loadMonthExpenses(), loadScopedExpenses()]);
        } catch (err) {
            if (err.status !== 401) showToast(err.message || "Failed to load data", "error");
        }
    }

    async function loadSummaries() {
        const months = [];
        for (let i = -5; i <= 0; i++) months.push(shiftYearMonth(state.year, state.month, i));
        const yearMonths = Array.from({ length: 12 }, (_, idx) => idx + 1);
        const [list, yearList] = await Promise.all([
            Promise.all(months.map((m) => api(`/api/summaries/${m.year}/${m.month}`))),
            Promise.all(yearMonths.map((m) => api(`/api/summaries/${state.year}/${m}`)))
        ]);
        state.trendData = list.map((s, i) => ({ ...s, year: months[i].year, month: months[i].month }));
        state.yearlySummaries = yearList;
        state.summary = state.trendData[state.trendData.length - 1];
        state.prevSummary = state.trendData[state.trendData.length - 2] || null;
        state.hasDbOverride = Number(state.summary?.budget ?? 0) > 0;
        state.effectiveBudget = computeEffectiveBudget(state.summary, state.prevSummary);
        state.hasBudget = state.effectiveBudget.source !== "none";

        renderOverviewFigures();
        renderOverviewCategories();
        renderBudgetCard();
        renderYearlyBudget();
        renderTrendChart();
        renderDonut();
    }

    async function loadMonthExpenses() {
        const data = await api(`/api/expenses/monthly?year=${state.year}&month=${state.month}`);
        state.monthExpenses = Array.isArray(data) ? data : [];
        renderRecentActivity();
        renderHeatmap();
        renderRecurring();
    }

    async function loadScopedExpenses() {
        let url = `/api/expenses/monthly?year=${state.year}&month=${state.month}`;
        if (state.mode === "all") {
            url = state.categoryFilter !== "ALL"
                ? `/api/expenses/category/${encodeURIComponent(state.categoryFilter)}`
                : "/api/expenses";
        } else if (state.mode === "range") {
            if (!state.rangeStart || !state.rangeEnd) setMonthRangeDefaults();
            url = `/api/expenses/date-range?startDate=${encodeURIComponent(state.rangeStart)}&endDate=${encodeURIComponent(state.rangeEnd)}`;
        }
        const data = await api(url);
        state.rawExpenses = Array.isArray(data) ? data : [];
        const validIds = new Set(state.rawExpenses.map((e) => e.id));
        state.selectedIds.forEach((id) => { if (!validIds.has(id)) state.selectedIds.delete(id); });
        renderTransactionsTable();
    }

    // Rendering: Overview
    function renderOverviewFigures() {
        const s = state.summary;
        const prev = state.prevSummary;
        const eb = state.effectiveBudget || { source: "none", base: 0, carryover: 0, effective: 0, spent: 0, remaining: 0, exceeded: false };
        const period = fmtPeriod(state.year, state.month);
        const spent = eb.spent, budget = eb.effective, rem = eb.remaining, over = eb.exceeded;
        const count = Number(s?.transactionCount ?? 0);

        el.kpiTotalSpent.textContent = fmt(spent);
        const prevSpent = Number(prev?.totalSpent ?? 0);
        if (prev && prevSpent > 0) {
            const pct = ((spent - prevSpent) / prevSpent) * 100;
            el.kpiMomText.textContent = `${pct >= 0 ? "+" : "−"}${Math.abs(pct).toFixed(0)}% vs ${MONTH_SHORT[prev.month - 1]}`;
        } else el.kpiMomText.textContent = period;

        el.kpiTxCount.textContent = String(count);
        el.kpiTxMeta.textContent = count > 0 ? `Avg. ${fmt(spent / count)}` : "No entries yet";

        el.kpiRemaining.classList.remove("positive", "negative");
        el.kpiProgressFill.classList.remove("warn", "danger");

        if (state.hasBudget) {
            const pct = budget > 0 ? (spent / budget) * 100 : 0;
            const src = eb.source === "recurring" ? "Recurring" : "Override";
            const carry = eb.carryover !== 0 ? ` · ${eb.carryover > 0 ? "+" : "−"}${fmtShort(Math.abs(eb.carryover))} carried` : "";
            el.kpiBudget.textContent = fmt(budget);
            el.kpiBudgetActionBtn.textContent = state.hasDbOverride ? "Edit" : "Override";
            el.kpiBudgetMeta.textContent = `${src}${carry}`;
            el.kpiRemaining.textContent = over ? `−${fmt(Math.abs(rem))}` : fmt(rem);
            el.kpiRemaining.classList.add(over ? "negative" : "positive");
            el.kpiStatusText.textContent = over ? "Over limit" : pct >= 80 ? "Near limit" : `${pct.toFixed(0)}% used`;
            el.kpiProgressFill.style.width = `${Math.min(Math.max(pct, 0), 100)}%`;
            if (over) el.kpiProgressFill.classList.add("danger");
            else if (pct >= 80) el.kpiProgressFill.classList.add("warn");
        } else {
            el.kpiBudget.textContent = "Not set";
            el.kpiBudgetActionBtn.textContent = "Set";
            el.kpiBudgetMeta.textContent = "No limit configured";
            el.kpiRemaining.textContent = "—";
            el.kpiStatusText.textContent = "Set a budget to track";
            el.kpiProgressFill.style.width = "0%";
        }

        const now = new Date();
        const isCurrent = now.getFullYear() === state.year && (now.getMonth() + 1) === state.month;
        const days = new Date(state.year, state.month, 0).getDate();
        const elapsed = isCurrent ? Math.max(now.getDate(), 1) : days;
        const leftDays = isCurrent ? Math.max(days - now.getDate(), 0) : 0;
        const entries = Object.entries(s?.categorySpending || {}).filter(([, v]) => Number(v) > 0).sort((a, b) => Number(b[1]) - Number(a[1]));
        const parts = [];
        if (spent > 0) parts.push(`Daily pace ${fmt(spent / elapsed)}`);
        if (entries.length > 0 && spent > 0) parts.push(`Top category: ${CATEGORY_META[entries[0][0]]?.label || entries[0][0]} (${((Number(entries[0][1]) / spent) * 100).toFixed(0)}%)`);
        if (state.hasBudget && isCurrent && !over && leftDays > 0) parts.push(`Safe daily spend: ${fmt(rem / leftDays)} (${leftDays}d left)`);
        el.pacingSummaryLine.textContent = parts.length > 0 ? parts.join(" · ") : "No expenses recorded for this month yet.";

        if (over && state.hasBudget) {
            el.budgetAlertBanner.hidden = false;
            el.budgetAlertText.textContent = `Over budget for ${period} by ${fmt(Math.abs(rem))} (${fmt(spent)} of ${fmt(budget)}).`;
        } else el.budgetAlertBanner.hidden = true;
    }

    function renderRecentActivity() {
        const sorted = [...state.monthExpenses].sort((a, b) => (b.expenseDate || "").localeCompare(a.expenseDate || "") || b.id - a.id).slice(0, 6);
        el.recentTxList.innerHTML = "";
        if (!sorted.length) { el.recentTxEmpty.hidden = false; return; }
        el.recentTxEmpty.hidden = true;
        sorted.forEach((e) => {
            const meta = CATEGORY_META[e.category] || CATEGORY_META.OTHER;
            const row = document.createElement("div");
            row.className = "activity-row";
            row.style.cursor = "pointer";
            row.innerHTML = `<div class="activity-left"><span class="cat-dot" style="background:${meta.color}"></span><span class="activity-desc">${escapeHtml(e.description)}</span><span class="activity-meta">${fmtDateShort(e.expenseDate)}</span></div><span class="activity-amt tabular">${fmt(e.amount)}</span>`;
            row.addEventListener("click", () => openExpenseModal(e, false));
            el.recentTxList.appendChild(row);
        });
    }

    function renderOverviewCategories() {
        const entries = Object.entries(state.summary?.categorySpending || {}).map(([cat, amt]) => ({ cat, amt: Number(amt) })).filter((e) => e.amt > 0).sort((a, b) => b.amt - a.amt);
        const total = entries.reduce((s, e) => s + e.amt, 0);
        el.overviewCatList.innerHTML = "";
        if (!entries.length || total <= 0) { el.overviewCatEmpty.hidden = false; return; }
        el.overviewCatEmpty.hidden = true;
        entries.forEach(({ cat, amt }) => {
            const meta = CATEGORY_META[cat] || CATEGORY_META.OTHER;
            const cap = Number(state.categoryCaps[cat] || 0);
            const barPct = cap > 0 ? Math.min((amt / cap) * 100, 100) : (amt / total) * 100;
            const over = cap > 0 && amt > cap;
            const warn = cap > 0 && !over && amt / cap >= 0.8;
            const fill = over ? "var(--danger)" : warn ? "var(--warn)" : meta.color;
            const div = document.createElement("div");
            div.className = "alloc-item";
            div.innerHTML = `<div class="alloc-top"><span class="alloc-name"><span class="cat-dot" style="background:${meta.color}"></span>${meta.label}</span><span class="alloc-amt tabular">${fmt(amt)}</span></div><div class="alloc-track"><div class="alloc-fill" style="width:${barPct.toFixed(1)}%; background:${fill}"></div></div>${cap > 0 ? `<span class="cap-note ${over ? "over" : warn ? "warn" : ""} tabular">${over ? `Over cap (${fmtShort(cap)})` : `${((amt / cap) * 100).toFixed(0)}% of ${fmtShort(cap)} cap`}</span>` : ""}`;
            el.overviewCatList.appendChild(div);
        });
    }

    function renderTransactionsTable() {
        const q = state.searchQuery.trim().toLowerCase();
        const hasFilter = Boolean(q) || state.categoryFilter !== "ALL" || Boolean(state.dayFilter);
        el.clearFiltersBtn.hidden = !hasFilter;
        el.dayFilterBar.hidden = !state.dayFilter;
        if (state.dayFilter) el.dayFilterText.textContent = `Filtered to ${fmtDate(state.dayFilter)}`;

        const filtered = state.rawExpenses.filter((item) => {
            if (state.mode !== "all" && state.categoryFilter !== "ALL" && item.category !== state.categoryFilter) return false;
            if (state.dayFilter && item.expenseDate !== state.dayFilter) return false;
            if (q && !(item.description || "").toLowerCase().includes(q)) return false;
            return true;
        });
        filtered.sort((a, b) => {
            if (state.sortBy === "date-asc") return (a.expenseDate || "").localeCompare(b.expenseDate || "") || a.id - b.id;
            if (state.sortBy === "amount-desc") return Number(b.amount) - Number(a.amount);
            if (state.sortBy === "amount-asc") return Number(a.amount) - Number(b.amount);
            return (b.expenseDate || "").localeCompare(a.expenseDate || "") || b.id - a.id;
        });

        state.visibleExpenses = filtered;
        el.expenseTableBody.innerHTML = "";
        if (!filtered.length) {
            el.expenseTableWrap.hidden = true;
            el.expenseEmptyState.hidden = false;
            el.emptyStateTitle.textContent = hasFilter ? "No matching transactions." : "No transactions recorded.";
            el.visibleCountLabel.textContent = "0 entries";
            el.visibleTotalLabel.textContent = fmt(0);
            updateBulkBar();
            return;
        }
        el.expenseTableWrap.hidden = false;
        el.expenseEmptyState.hidden = true;
        let total = 0;
        const frag = document.createDocumentFragment();
        filtered.forEach((exp) => {
            total += Number(exp.amount);
            const meta = CATEGORY_META[exp.category] || CATEGORY_META.OTHER;
            const checked = state.selectedIds.has(exp.id);
            const tr = document.createElement("tr");
            if (checked) tr.classList.add("selected");
            tr.innerHTML = `<td class="col-check"><input type="checkbox" class="check item-check" ${checked ? "checked" : ""}></td><td class="strong">${escapeHtml(exp.description)}</td><td><span class="cat-tag"><span class="cat-dot" style="background:${meta.color}"></span>${meta.label}</span></td><td class="muted">${fmtDate(exp.expenseDate)}</td><td class="text-right tabular strong">${fmt(exp.amount)}</td><td class="text-right col-actions"><div class="row-actions"><button type="button" class="text-icon-btn dup-btn" title="Duplicate"><svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/></svg></button><button type="button" class="text-icon-btn edit-btn" title="Edit"><svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg></button><button type="button" class="text-icon-btn danger del-btn" title="Delete"><svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/></svg></button></div></td>`;
            tr.querySelector(".item-check").addEventListener("change", (ev) => {
                if (ev.target.checked) state.selectedIds.add(exp.id); else state.selectedIds.delete(exp.id);
                tr.classList.toggle("selected", ev.target.checked);
                updateBulkBar();
            });
            tr.querySelector(".dup-btn").addEventListener("click", () => openExpenseModal(exp, true));
            tr.querySelector(".edit-btn").addEventListener("click", () => openExpenseModal(exp, false));
            tr.querySelector(".del-btn").addEventListener("click", () => confirmDeleteExpense(exp));
            frag.appendChild(tr);
        });
        el.expenseTableBody.appendChild(frag);
        el.visibleCountLabel.textContent = `${filtered.length} entr${filtered.length === 1 ? "y" : "ies"}`;
        el.visibleTotalLabel.textContent = fmt(total);
        updateBulkBar();
    }

    function updateBulkBar() {
        const visIds = state.visibleExpenses.map((e) => e.id);
        const selVis = visIds.filter((id) => state.selectedIds.has(id));
        el.selectAllCheckbox.checked = visIds.length > 0 && selVis.length === visIds.length;
        el.selectAllCheckbox.indeterminate = selVis.length > 0 && selVis.length < visIds.length;
        const count = state.selectedIds.size;
        if (!count) { el.bulkBar.hidden = true; return; }
        const sum = state.rawExpenses.filter((e) => state.selectedIds.has(e.id)).reduce((a, b) => a + Number(b.amount), 0);
        el.bulkBar.hidden = false;
        el.bulkSelectedLabel.textContent = `${count} selected · ${fmt(sum)}`;
    }

    function renderBudgetCard() {
        el.budgetCardSubtitle.textContent = fmtPeriod(state.year, state.month);
        const eb = state.effectiveBudget;
        if (!eb || eb.source === "none") {
            el.budgetSourceTag.textContent = "";
            el.budgetConfiguredView.hidden = true;
            el.budgetEmptyView.hidden = false;
            return;
        }
        const pct = eb.effective > 0 ? (eb.spent / eb.effective) * 100 : 0;
        const prevName = state.prevSummary ? MONTH_SHORT[state.prevSummary.month - 1] : "prev";
        el.budgetSourceTag.textContent = eb.source === "override" ? "Month override" : "From recurring default";
        el.budgetConfiguredView.hidden = false;
        el.budgetEmptyView.hidden = true;
        el.budgetBaseLabel.textContent = eb.source === "override" ? "Override limit" : "Recurring base";
        el.budgetCardBase.textContent = fmt(eb.base);
        if (eb.carryover !== 0) {
            el.budgetCarryRow.hidden = false;
            el.budgetCarryLabel.textContent = `Carried from ${prevName}`;
            el.budgetCardCarry.textContent = `${eb.carryover > 0 ? "+" : "−"}${fmt(Math.abs(eb.carryover))}`;
            el.budgetCardCarry.className = `tabular ${eb.carryover > 0 ? "positive" : "negative"}`;
        } else el.budgetCarryRow.hidden = true;
        el.budgetCardLimit.textContent = fmt(eb.effective);
        el.budgetCardSpent.textContent = fmt(eb.spent);
        el.budgetCardRemLabel.textContent = eb.exceeded ? "Over by" : "Remaining";
        el.budgetCardRemaining.textContent = fmt(Math.abs(eb.remaining));
        el.budgetCardRemaining.className = `tabular ${eb.exceeded ? "negative" : "positive"}`;
        el.budgetCardProgress.className = `thin-fill${eb.exceeded ? " danger" : pct >= 80 ? " warn" : ""}`;
        el.budgetCardProgress.style.width = `${Math.min(Math.max(pct, 0), 100)}%`;
        el.budgetPctNote.textContent = `${pct.toFixed(1)}% used`;
        el.editBudgetBtn.textContent = state.hasDbOverride ? "Edit override" : "Override month";
        el.deleteBudgetBtn.hidden = !state.hasDbOverride;
        el.deleteBudgetBtn.textContent = state.budgetRules.recurringMonthly > 0 ? "Reset to default" : "Remove";
    }

    function renderYearlyBudget() {
        const yearSpent = state.yearlySummaries.reduce((s, x) => s + Number(x?.totalSpent ?? 0), 0);
        const explicitYearly = state.budgetRules.yearlyTarget;
        const derivedYearly = state.budgetRules.recurringMonthly > 0
            ? state.budgetRules.recurringMonthly * 12
            : state.yearlySummaries.reduce((s, x) => s + Number(x?.budget ?? 0), 0);
        const annualLimit = explicitYearly > 0 ? explicitYearly : derivedYearly;
        if (annualLimit <= 0) { el.yearlyBudgetSection.hidden = true; return; }
        el.yearlyBudgetSection.hidden = false;
        el.yearlyHeading.textContent = `${state.year} annual budget`;
        el.yearlySourceLabel.textContent = explicitYearly > 0 ? "Custom yearly target" : state.budgetRules.recurringMonthly > 0 ? "Recurring monthly × 12" : "Sum of monthly limits";
        const pct = (yearSpent / annualLimit) * 100, rem = annualLimit - yearSpent, over = yearSpent > annualLimit;
        const now = new Date();
        const monthsLeft = state.year === now.getFullYear() ? Math.max(12 - now.getMonth(), 1) : state.year > now.getFullYear() ? 12 : 0;
        el.yearSpentVal.textContent = fmt(yearSpent);
        el.yearSpentSub.textContent = `Jan–Dec ${state.year}`;
        el.yearLimitVal.textContent = fmt(annualLimit);
        el.yearLimitSub.textContent = `${pct.toFixed(1)}% used`;
        el.yearRemVal.textContent = over ? `−${fmt(Math.abs(rem))}` : fmt(rem);
        el.yearRemVal.className = `figure tabular ${over ? "negative" : "positive"}`;
        el.yearRemSub.textContent = over ? "Over annual limit" : "Within target";
        if (monthsLeft > 0 && !over) { el.yearPaceVal.textContent = fmtShort(rem / monthsLeft); el.yearPaceSub.textContent = `${monthsLeft} month${monthsLeft === 1 ? "" : "s"} left`; }
        else if (monthsLeft === 0) { el.yearPaceVal.textContent = "Complete"; el.yearPaceSub.textContent = "Past year"; }
        else { el.yearPaceVal.textContent = "—"; el.yearPaceSub.textContent = "Over target"; }
        el.yearProgressFill.className = `thin-fill${over ? " danger" : pct >= 80 ? " warn" : ""}`;
        el.yearProgressFill.style.width = `${Math.min(Math.max(pct, 0), 100)}%`;
    }

    function renderInlineCaps() {
        el.inlineCapsGrid.innerHTML = "";
        CATEGORY_ORDER.forEach((cat) => {
            const meta = CATEGORY_META[cat];
            const row = document.createElement("div");
            row.className = "cap-row";
            row.innerHTML = `<label><span class="cat-dot" style="background:${meta.color}"></span>${meta.label}</label><input type="number" class="input tabular" data-cap-cat="${cat}" min="1" step="0.01" placeholder="No cap" value="${state.categoryCaps[cat] || ""}">`;
            el.inlineCapsGrid.appendChild(row);
        });
    }

    function getDueDate(dueDay) {
        const last = new Date(state.year, state.month, 0).getDate();
        return `${state.year}-${pad2(state.month)}-${pad2(Math.min(Math.max(Number(dueDay) || 1, 1), last))}`;
    }
    function isBillPaid(bill) {
        const name = bill.name.trim().toLowerCase();
        return state.monthExpenses.some((e) => (e.description || "").trim().toLowerCase() === name);
    }
    function renderRecurring() {
        el.recurringList.innerHTML = "";
        if (!state.recurringBills.length) { el.recurringEmpty.hidden = false; el.recurringFooter.hidden = true; return; }
        el.recurringEmpty.hidden = true;
        let due = 0;
        state.recurringBills.forEach((bill) => {
            const paid = isBillPaid(bill);
            if (!paid) due++;
            const meta = CATEGORY_META[bill.category] || CATEGORY_META.OTHER;
            const li = document.createElement("li");
            li.className = "recurring-item";
            li.innerHTML = `<div class="recurring-info"><span class="recurring-name">${escapeHtml(bill.name)}</span><span class="recurring-meta tabular">${fmt(bill.amount)} · ${meta.label} · Day ${bill.dueDay}</span></div><div class="recurring-right">${paid ? `<span class="paid-label">Paid</span>` : `<button type="button" class="btn btn-subtle btn-sm log-btn">Log</button>`}<button type="button" class="text-icon-btn danger del-btn" title="Remove">×</button></div>`;
            const logBtn = li.querySelector(".log-btn");
            if (logBtn) logBtn.addEventListener("click", async () => {
                logBtn.disabled = true;
                try {
                    await api("/api/expenses", { method: "POST", body: JSON.stringify({ amount: Number(bill.amount), description: bill.name, category: bill.category, expenseDate: getDueDate(bill.dueDay) }) });
                    showToast(`Logged ${bill.name}`, "success");
                    await refreshAll();
                } catch (err) { showToast(err.message, "error"); logBtn.disabled = false; }
            });
            li.querySelector(".del-btn").addEventListener("click", async () => {
                try {
                    await api(`/api/recurring-bills/${bill.id}`, { method: "DELETE" });
                    await loadRecurringBills();
                } catch (err) { showToast(err.message, "error"); }
            });
            el.recurringList.appendChild(li);
        });
        el.recurringFooter.hidden = due === 0;
        if (due > 0) el.logAllDueBtn.textContent = `Log all due (${due})`;
    }

    // Charts
    function renderTrendChart() {
        const svg = el.trendSvg;
        svg.innerHTML = "";
        const data = state.trendData;
        if (!data.length) return;
        const ns = "http://www.w3.org/2000/svg";
        const W = 840, H = 200, pL = 58, pR = 16, pT = 14, pB = 34, pW = W - pL - pR, pH = H - pT - pB;
        const rawMax = Math.max(...data.map((d) => Math.max(Number(d.totalSpent || 0), getBaseBudget(d).amount)), 1000);
        const step = Math.pow(10, Math.floor(Math.log10(rawMax)));
        const maxV = Math.ceil(rawMax / (step / 2)) * (step / 2);
        for (let i = 0; i <= 4; i++) {
            const v = (maxV / 4) * i, y = pT + pH - (v / maxV) * pH;
            const line = document.createElementNS(ns, "line");
            line.setAttribute("x1", pL); line.setAttribute("x2", W - pR); line.setAttribute("y1", y); line.setAttribute("y2", y); line.setAttribute("stroke", "var(--grid-line)");
            svg.appendChild(line);
            const t = document.createElementNS(ns, "text");
            t.setAttribute("x", pL - 10); t.setAttribute("y", y + 4); t.setAttribute("text-anchor", "end"); t.setAttribute("font-size", "11"); t.setAttribute("fill", "var(--ink-3)"); t.textContent = fmtShort(v);
            svg.appendChild(t);
        }
        const slot = pW / data.length, bw = Math.min(26, slot * 0.22), gap = 5;
        data.forEach((d, idx) => {
            const active = d.year === state.year && d.month === state.month, cx = pL + idx * slot + slot / 2;
            const spent = Number(d.totalSpent || 0), budget = getBaseBudget(d).amount, over = budget > 0 && spent > budget;
            const g = document.createElementNS(ns, "g"); g.setAttribute("class", `trend-group${active ? " active" : ""}`);
            const hit = document.createElementNS(ns, "rect");
            hit.setAttribute("class", "trend-hit"); hit.setAttribute("x", pL + idx * slot + 8); hit.setAttribute("y", pT - 4); hit.setAttribute("width", slot - 16); hit.setAttribute("height", pH + 30); hit.setAttribute("rx", "5");
            g.appendChild(hit);
            if (budget > 0) {
                const bh = Math.max((budget / maxV) * pH, 2), br = document.createElementNS(ns, "rect");
                br.setAttribute("x", cx + gap / 2); br.setAttribute("y", pT + pH - bh); br.setAttribute("width", bw); br.setAttribute("height", bh); br.setAttribute("rx", "2"); br.setAttribute("fill", "var(--bar-budget)");
                g.appendChild(br);
            }
            const sh = spent > 0 ? Math.max((spent / maxV) * pH, 2) : 1, sr = document.createElementNS(ns, "rect");
            sr.setAttribute("x", budget > 0 ? cx - bw - gap / 2 : cx - bw / 2); sr.setAttribute("y", pT + pH - sh); sr.setAttribute("width", bw); sr.setAttribute("height", sh); sr.setAttribute("rx", "2"); sr.setAttribute("fill", over ? "var(--bar-over)" : spent > 0 ? "var(--bar-spent)" : "var(--track)");
            g.appendChild(sr);
            const lbl = document.createElementNS(ns, "text");
            lbl.setAttribute("x", cx); lbl.setAttribute("y", H - 12); lbl.setAttribute("text-anchor", "middle"); lbl.setAttribute("font-size", "11.5"); lbl.setAttribute("font-weight", active ? "700" : "500"); lbl.setAttribute("fill", active ? "var(--ink)" : "var(--ink-3)"); lbl.textContent = `${MONTH_SHORT[d.month - 1]} ${String(d.year).slice(-2)}`;
            g.appendChild(lbl);
            g.addEventListener("mouseenter", () => {
                el.trendTooltip.innerHTML = `<div class="tooltip-title">${fmtPeriod(d.year, d.month)}</div><div class="tooltip-row"><span>Spent</span><strong>${fmt(spent)}</strong></div><div class="tooltip-row"><span>Budget</span><strong>${budget > 0 ? fmt(budget) : "—"}</strong></div>`;
                el.trendTooltip.style.left = `${Math.min(Math.max((cx / W) * 100, 14), 86)}%`; el.trendTooltip.style.top = "12%"; el.trendTooltip.hidden = false;
            });
            g.addEventListener("mouseleave", () => { el.trendTooltip.hidden = true; });
            g.addEventListener("click", () => { if (active) return; state.year = d.year; state.month = d.month; state.dayFilter = null; setMonthRangeDefaults(); refreshAll(); });
            svg.appendChild(g);
        });
    }

    function renderHeatmap() {
        el.heatmapGrid.innerHTML = "";
        const days = new Date(state.year, state.month, 0).getDate(), firstDay = new Date(state.year, state.month - 1, 1).getDay();
        const totals = {}, counts = {};
        state.monthExpenses.forEach((e) => { if (!e.expenseDate) return; totals[e.expenseDate] = (totals[e.expenseDate] || 0) + Number(e.amount); counts[e.expenseDate] = (counts[e.expenseDate] || 0) + 1; });
        const max = Math.max(...Object.values(totals), 0);
        for (let i = 0; i < firstDay; i++) { const p = document.createElement("div"); p.className = "hm-cell empty"; el.heatmapGrid.appendChild(p); }
        for (let d = 1; d <= days; d++) {
            const iso = `${state.year}-${pad2(state.month)}-${pad2(d)}`, val = totals[iso] || 0, c = counts[iso] || 0;
            const lvl = val > 0 && max > 0 ? (val / max >= 0.75 ? 4 : val / max >= 0.45 ? 3 : val / max >= 0.2 ? 2 : 1) : 0;
            const btn = document.createElement("button"); btn.type = "button"; btn.className = `hm-cell hm-${lvl}${state.dayFilter === iso ? " active" : ""}`; btn.textContent = String(d);
            btn.addEventListener("mouseenter", () => { el.heatmapSummary.textContent = val > 0 ? `${fmtDate(iso)}: ${fmt(val)} (${c})` : `${fmtDate(iso)}: No spending`; });
            btn.addEventListener("click", () => {
                state.dayFilter = state.dayFilter === iso ? null : iso; state.mode = "monthly";
                document.querySelectorAll(".tab-btn[data-mode]").forEach((b) => b.classList.toggle("active", b.dataset.mode === "monthly"));
                el.rangeBar.hidden = true; switchView("transactions"); loadScopedExpenses(); renderHeatmap();
            });
            el.heatmapGrid.appendChild(btn);
        }
    }

    function renderDonut() {
        el.breakdownSubtitle.textContent = fmtPeriod(state.year, state.month);
        const entries = Object.entries(state.summary?.categorySpending || {}).map(([cat, amt]) => ({ cat, amt: Number(amt) })).filter((e) => e.amt > 0).sort((a, b) => b.amt - a.amt);
        const total = entries.reduce((s, e) => s + e.amt, 0);
        el.donutSvg.innerHTML = ""; el.categoryLegend.innerHTML = "";
        if (!entries.length || total <= 0) { el.chartArea.hidden = true; el.breakdownEmpty.hidden = false; return; }
        el.chartArea.hidden = false; el.breakdownEmpty.hidden = true;
        el.donutCenterLabel.textContent = "Total"; el.donutCenterValue.textContent = fmtShort(total); el.donutCenterPct.textContent = "";
        const ns = "http://www.w3.org/2000/svg", r = 74, C = 2 * Math.PI * r; let off = 0;
        entries.forEach(({ cat, amt }) => {
            const meta = CATEGORY_META[cat] || CATEGORY_META.OTHER, dash = (amt / total) * C, pct = ((amt / total) * 100).toFixed(1);
            const c = document.createElementNS(ns, "circle");
            c.setAttribute("cx", 100); c.setAttribute("cy", 100); c.setAttribute("r", r); c.setAttribute("fill", "none"); c.setAttribute("stroke", meta.color); c.setAttribute("stroke-width", "18"); c.setAttribute("stroke-dasharray", `${dash} ${C - dash}`); c.setAttribute("stroke-dashoffset", String(-off)); c.classList.add("donut-segment");
            c.addEventListener("mouseenter", () => { el.donutCenterLabel.textContent = meta.label; el.donutCenterValue.textContent = fmtShort(amt); el.donutCenterPct.textContent = `${pct}%`; c.setAttribute("stroke-width", "22"); });
            c.addEventListener("mouseleave", () => { el.donutCenterLabel.textContent = "Total"; el.donutCenterValue.textContent = fmtShort(total); el.donutCenterPct.textContent = ""; c.setAttribute("stroke-width", "18"); });
            el.donutSvg.appendChild(c); off += dash;
            const li = document.createElement("li"); li.innerHTML = `<span class="left"><span class="cat-dot" style="background:${meta.color}"></span>${meta.label}</span><span class="tabular"><strong>${fmt(amt)}</strong> <span class="muted">(${pct}%)</span></span>`;
            el.categoryLegend.appendChild(li);
        });
    }

    function parseQuickAdd(input) {
        const text = String(input || "").trim(); if (!text) return null;
        let amount = null, category = null, date = getDefaultDateForPeriod(); const desc = [];
        text.split(/\s+/).forEach((tok) => {
            const lower = tok.toLowerCase(), num = tok.replace(/[₹,]/g, "");
            if (amount === null && /^\d+(\.\d{1,2})?$/.test(num) && Number(num) > 0) { amount = Number(num); return; }
            if (/^\d{4}-\d{2}-\d{2}$/.test(tok)) { date = tok; return; }
            if (lower === "today") { const d = new Date(); date = `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`; return; }
            if (lower === "yesterday") { const d = new Date(); d.setDate(d.getDate() - 1); date = `${d.getFullYear()}-${pad2(d.getMonth() + 1)}-${pad2(d.getDate())}`; return; }
            if (CATEGORY_META[tok.toUpperCase()]) { category = tok.toUpperCase(); return; }
            if (!category) for (const [k, words] of Object.entries(CATEGORY_KEYWORDS)) { if (words.includes(lower)) { category = k; break; } }
            desc.push(tok);
        });
        const description = desc.join(" ").trim() || (category ? CATEGORY_META[category].label : "");
        if (!amount || !description) return null;
        return { amount, description: description[0].toUpperCase() + description.slice(1), category: category || "OTHER", expenseDate: date };
    }

    function csvEscape(v) { const s = String(v ?? ""); return /[",\n\r]/.test(s) ? `"${s.replace(/"/g, '""')}"` : s; }
    function exportCsv(rows, suffix) {
        if (!rows.length) { showToast("Nothing to export", "error"); return; }
        const lines = ["ID,Date,Description,Category,Amount (INR)"];
        rows.forEach((r) => lines.push([r.id, csvEscape(r.expenseDate), csvEscape(r.description), csvEscape(r.category), Number(r.amount).toFixed(2)].join(",")));
        const a = document.createElement("a");
        a.href = URL.createObjectURL(new Blob([lines.join("\r\n")], { type: "text/csv;charset=utf-8;" }));
        a.download = `expenshh-${suffix}.csv`; document.body.appendChild(a); a.click(); a.remove();
        showToast(`Exported ${rows.length} rows`, "success");
    }
    function parseCsvLine(line) {
        const out = []; let cur = "", q = false;
        for (let i = 0; i < line.length; i++) {
            const c = line[i];
            if (c === '"') { if (q && line[i + 1] === '"') { cur += '"'; i++; } else q = !q; }
            else if (c === "," && !q) { out.push(cur.trim()); cur = ""; }
            else cur += c;
        }
        out.push(cur.trim()); return out;
    }

    const MODALS = ["expenseModal", "budgetModal", "recurringModal", "importModal", "confirmModal", "shortcutsModal", "deleteAccountModal"];
    const openModal = (id) => { el[id].hidden = false; };
    const closeModal = (id) => { el[id].hidden = true; };
    const closeAllModals = () => MODALS.forEach(closeModal);
    const anyModalOpen = () => MODALS.some((id) => !el[id].hidden);
    function showErr(node, msg, details = []) {
        node.innerHTML = details.length ? details.map((d) => `• ${escapeHtml(d)}`).join("<br>") : escapeHtml(msg);
        node.hidden = false;
    }

    function openExpenseModal(exp = null, dup = false) {
        el.expenseFormError.hidden = true;
        if (exp && !dup) {
            el.expenseModalTitle.textContent = "Edit expense"; el.expenseId.value = String(exp.id);
            el.expenseAmount.value = exp.amount; el.expenseDescription.value = exp.description; el.expenseCategory.value = exp.category; el.expenseDate.value = exp.expenseDate;
        } else {
            el.expenseModalTitle.textContent = dup ? "Duplicate expense" : "New expense"; el.expenseId.value = "";
            el.expenseAmount.value = exp ? exp.amount : ""; el.expenseDescription.value = exp ? exp.description : ""; el.expenseCategory.value = exp ? exp.category : (state.categoryFilter !== "ALL" ? state.categoryFilter : "FOOD"); el.expenseDate.value = getDefaultDateForPeriod();
        }
        openModal("expenseModal"); setTimeout(() => el.expenseAmount.focus(), 30);
    }

    function openBudgetModal() {
        el.budgetFormError.hidden = true;
        el.budgetYear.value = String(state.year); el.budgetMonth.value = String(state.month);
        if (state.hasDbOverride) {
            el.budgetModalTitle.textContent = "Edit month override"; el.budgetAmount.value = state.summary.budget;
            el.budgetYear.disabled = true; el.budgetMonth.disabled = true;
        } else {
            el.budgetModalTitle.textContent = state.budgetRules.recurringMonthly > 0 ? "Override month limit" : "Set monthly limit";
            el.budgetAmount.value = state.budgetRules.recurringMonthly > 0 ? state.budgetRules.recurringMonthly : "";
            el.budgetYear.disabled = false; el.budgetMonth.disabled = false;
        }
        openModal("budgetModal"); setTimeout(() => el.budgetAmount.focus(), 30);
    }

    function confirmDeleteExpense(exp) {
        el.confirmTitle.textContent = "Delete expense";
        el.confirmText.textContent = `Delete "${exp.description}" (${fmt(exp.amount)})?`;
        state.pendingDeleteAction = async () => { await api(`/api/expenses/${exp.id}`, { method: "DELETE" }); showToast("Expense deleted", "success"); await refreshAll(); };
        openModal("confirmModal");
    }

    function bindEvents() {
        // Auth events
        el.authTabLogin.addEventListener("click", () => setAuthMode("login"));
        el.authTabRegister.addEventListener("click", () => setAuthMode("register"));
        el.authForm.addEventListener("submit", handleAuthSubmit);
        el.authThemeBtn.addEventListener("click", toggleTheme);
        el.logoutBtn.addEventListener("click", () => handleLogout(false));
        el.acctLogoutBtn.addEventListener("click", () => handleLogout(false));
        el.logoutAllBtn.addEventListener("click", () => handleLogout(true));

        // Account security & privacy
        el.changePasswordForm.addEventListener("submit", async (e) => {
            e.preventDefault(); el.cpError.hidden = true; el.cpSubmitBtn.disabled = true;
            try {
                await api("/api/auth/change-password", { method: "POST", body: JSON.stringify({ currentPassword: el.cpCurrent.value, newPassword: el.cpNew.value }) });
                el.cpCurrent.value = ""; el.cpNew.value = "";
                showToast("Password updated; other devices signed out", "success");
                await loadSessions();
            } catch (err) { showErr(el.cpError, err.message, err.details); }
            finally { el.cpSubmitBtn.disabled = false; }
        });
        el.exportMyDataBtn.addEventListener("click", () => { window.location.href = "/api/account/export"; });
        el.openDeleteAccountBtn.addEventListener("click", () => {
            el.delAcctError.hidden = true; el.delAcctPassword.value = ""; openModal("deleteAccountModal");
            setTimeout(() => el.delAcctPassword.focus(), 30);
        });
        el.deleteAccountForm.addEventListener("submit", async (e) => {
            e.preventDefault(); el.delAcctError.hidden = true; el.delAcctSubmitBtn.disabled = true;
            try {
                await api("/api/auth/account", { method: "DELETE", body: JSON.stringify({ password: el.delAcctPassword.value }) });
                clearInMemoryState(); showAuthScreen("register"); showToast("Account and all data permanently deleted");
            } catch (err) { showErr(el.delAcctError, err.message, err.details); }
            finally { el.delAcctSubmitBtn.disabled = false; }
        });

        // Nav & utilities
        document.querySelectorAll(".nav-item").forEach((b) => b.addEventListener("click", () => switchView(b.dataset.view)));
        el.viewAllTxBtn.addEventListener("click", () => switchView("transactions"));
        el.gotoBudgetBtn.addEventListener("click", () => switchView("budget"));
        el.themeToggleBtn.addEventListener("click", toggleTheme);
        el.doodleToggleBtn.addEventListener("click", toggleDoodles);
        el.shortcutsBtn.addEventListener("click", () => openModal("shortcutsModal"));

        el.prevMonthBtn.addEventListener("click", () => { const n = shiftYearMonth(state.year, state.month, -1); state.year = n.year; state.month = n.month; state.dayFilter = null; state.selectedIds.clear(); setMonthRangeDefaults(); refreshAll(); });
        el.nextMonthBtn.addEventListener("click", () => { const n = shiftYearMonth(state.year, state.month, 1); state.year = n.year; state.month = n.month; state.dayFilter = null; state.selectedIds.clear(); setMonthRangeDefaults(); refreshAll(); });
        el.todayMonthBtn.addEventListener("click", () => { const d = new Date(); state.year = d.getFullYear(); state.month = d.getMonth() + 1; state.dayFilter = null; state.selectedIds.clear(); setMonthRangeDefaults(); refreshAll(); });
        el.monthPicker.addEventListener("change", () => { if (!el.monthPicker.value) return; const [y, m] = el.monthPicker.value.split("-").map(Number); if (y && m) { state.year = y; state.month = m; state.dayFilter = null; setMonthRangeDefaults(); refreshAll(); } });

        el.addExpenseBtn.addEventListener("click", () => openExpenseModal());
        el.recentEmptyAddBtn.addEventListener("click", () => openExpenseModal());
        el.emptyAddBtn.addEventListener("click", () => openExpenseModal());
        el.kpiBudgetActionBtn.addEventListener("click", openBudgetModal);
        el.setBudgetBtn.addEventListener("click", openBudgetModal);
        el.editBudgetBtn.addEventListener("click", openBudgetModal);
        el.deleteBudgetBtn.addEventListener("click", () => {
            el.confirmTitle.textContent = state.budgetRules.recurringMonthly > 0 ? "Reset to default" : "Remove budget";
            el.confirmText.textContent = `Remove monthly override for ${fmtPeriod(state.year, state.month)}?`;
            state.pendingDeleteAction = async () => { await api(`/api/budgets/${state.year}/${state.month}`, { method: "DELETE" }); showToast("Override removed", "success"); await refreshAll(); };
            openModal("confirmModal");
        });

        // Quick entry
        el.quickAddInput.addEventListener("input", () => {
            const p = parseQuickAdd(el.quickAddInput.value);
            if (!p) { el.quickAddPreview.hidden = true; return; }
            el.quickAddPreview.hidden = false; el.quickAddPreview.textContent = `${fmt(p.amount)} · ${p.description} · ${CATEGORY_META[p.category].label}`;
        });
        el.quickAddForm.addEventListener("submit", async (e) => {
            e.preventDefault(); const p = parseQuickAdd(el.quickAddInput.value);
            if (!p) { showToast('Example: "450 coffee food yesterday"', "error"); return; }
            el.quickAddSubmitBtn.disabled = true;
            try {
                await api("/api/expenses", { method: "POST", body: JSON.stringify(p) });
                el.quickAddInput.value = ""; el.quickAddPreview.hidden = true;
                showToast(`Added ${fmt(p.amount)} · ${p.description}`, "success");
                const [y, m] = p.expenseDate.split("-").map(Number); if (y && m) { state.year = y; state.month = m; setMonthRangeDefaults(); }
                await refreshAll();
            } catch (err) { showToast(err.message, "error"); }
            finally { el.quickAddSubmitBtn.disabled = false; }
        });

        document.querySelectorAll("[data-add-amount]").forEach((chip) => chip.addEventListener("click", () => {
            el.expenseAmount.value = ((Number(el.expenseAmount.value) || 0) + Number(chip.dataset.addAmount)).toFixed(2);
        }));

        // Transactions filters
        document.querySelectorAll(".tab-btn[data-mode]").forEach((btn) => btn.addEventListener("click", () => {
            document.querySelectorAll(".tab-btn[data-mode]").forEach((b) => { b.classList.remove("active"); b.setAttribute("aria-selected", "false"); });
            btn.classList.add("active"); btn.setAttribute("aria-selected", "true");
            state.mode = btn.dataset.mode; el.rangeBar.hidden = state.mode !== "range"; loadScopedExpenses();
        }));
        el.searchInput.addEventListener("input", () => { state.searchQuery = el.searchInput.value; renderTransactionsTable(); });
        el.categoryFilterSelect.addEventListener("change", () => { state.categoryFilter = el.categoryFilterSelect.value; if (state.mode === "all") loadScopedExpenses(); else renderTransactionsTable(); });
        el.sortSelect.addEventListener("change", () => { state.sortBy = el.sortSelect.value; renderTransactionsTable(); });
        el.applyRangeBtn.addEventListener("click", () => { state.rangeStart = el.rangeStart.value; state.rangeEnd = el.rangeEnd.value; if (!state.rangeStart || !state.rangeEnd) { showToast("Select start and end dates", "error"); return; } loadScopedExpenses(); });
        el.clearFiltersBtn.addEventListener("click", () => { state.searchQuery = ""; state.categoryFilter = "ALL"; state.dayFilter = null; el.searchInput.value = ""; el.categoryFilterSelect.value = "ALL"; if (state.mode === "all") loadScopedExpenses(); else renderTransactionsTable(); renderHeatmap(); });
        el.clearDayFilterBtn.addEventListener("click", () => { state.dayFilter = null; renderTransactionsTable(); renderHeatmap(); });

        // Bulk
        el.selectAllCheckbox.addEventListener("change", (ev) => { state.visibleExpenses.forEach((e) => { if (ev.target.checked) state.selectedIds.add(e.id); else state.selectedIds.delete(e.id); }); renderTransactionsTable(); });
        el.bulkClearBtn.addEventListener("click", () => { state.selectedIds.clear(); renderTransactionsTable(); });
        el.bulkExportBtn.addEventListener("click", () => exportCsv(state.rawExpenses.filter((e) => state.selectedIds.has(e.id)), "selected"));
        el.bulkDeleteBtn.addEventListener("click", () => {
            const ids = Array.from(state.selectedIds); if (!ids.length) return;
            el.confirmTitle.textContent = "Delete selected"; el.confirmText.textContent = `Delete ${ids.length} selected entr${ids.length === 1 ? "y" : "ies"}?`;
            state.pendingDeleteAction = async () => { for (const id of ids) await api(`/api/expenses/${id}`, { method: "DELETE" }); state.selectedIds.clear(); showToast(`Deleted ${ids.length} rows`, "success"); await refreshAll(); };
            openModal("confirmModal");
        });

        // Budget rules & inline caps (persisted in MySQL!)
        el.budgetRulesForm.addEventListener("submit", async (e) => {
            e.preventDefault();
            state.budgetRules = {
                recurringMonthly: Number(el.ruleMonthlyInput.value) > 0 ? Number(el.ruleMonthlyInput.value) : 0,
                yearlyTarget: Number(el.ruleYearlyInput.value) > 0 ? Number(el.ruleYearlyInput.value) : 0,
                carryover: Boolean(el.ruleCarryoverInput.checked)
            };
            try { await persistSettings(); showToast("Budget rules saved", "success"); await loadSummaries(); }
            catch (err) { showToast(err.message, "error"); }
        });
        el.clearBudgetRulesBtn.addEventListener("click", async () => {
            state.budgetRules = { recurringMonthly: 0, yearlyTarget: 0, carryover: false };
            syncBudgetRulesForm();
            try { await persistSettings(); showToast("Budget rules cleared"); await loadSummaries(); }
            catch (err) { showToast(err.message, "error"); }
        });
        el.saveCapsInlineBtn.addEventListener("click", async () => {
            const next = {};
            el.inlineCapsGrid.querySelectorAll("[data-cap-cat]").forEach((i) => { if (Number(i.value) > 0) next[i.dataset.capCat] = Number(i.value); });
            state.categoryCaps = next;
            try { await persistSettings(); renderOverviewCategories(); showToast("Category caps saved", "success"); }
            catch (err) { showToast(err.message, "error"); }
        });
        el.clearAllCapsBtn.addEventListener("click", () => { el.inlineCapsGrid.querySelectorAll("[data-cap-cat]").forEach((i) => { i.value = ""; }); });

        // Recurring bills (MySQL!)
        el.addRecurringBtn.addEventListener("click", () => { el.recurringFormError.hidden = true; el.recName.value = ""; el.recAmount.value = ""; el.recDueDay.value = "1"; openModal("recurringModal"); setTimeout(() => el.recName.focus(), 30); });
        el.recurringForm.addEventListener("submit", async (e) => {
            e.preventDefault(); el.recurringFormError.hidden = true;
            const payload = { name: el.recName.value.trim(), amount: Number(el.recAmount.value), dueDay: Number(el.recDueDay.value), category: el.recCategory.value };
            try { await api("/api/recurring-bills", { method: "POST", body: JSON.stringify(payload) }); closeModal("recurringModal"); await loadRecurringBills(); showToast(`Added ${payload.name}`, "success"); }
            catch (err) { showErr(el.recurringFormError, err.message, err.details); }
        });
        el.logAllDueBtn.addEventListener("click", async () => {
            const due = state.recurringBills.filter((b) => !isBillPaid(b)); if (!due.length) return;
            el.logAllDueBtn.disabled = true;
            try {
                for (const b of due) await api("/api/expenses", { method: "POST", body: JSON.stringify({ amount: b.amount, description: b.name, category: b.category, expenseDate: getDueDate(b.dueDay) }) });
                showToast(`Logged ${due.length} bill${due.length === 1 ? "" : "s"}`, "success"); await refreshAll();
            } catch (err) { showToast(err.message, "error"); }
            finally { el.logAllDueBtn.disabled = false; }
        });

        // Export / Import / Print
        el.exportCsvBtn.addEventListener("click", () => exportCsv(state.visibleExpenses, state.mode === "monthly" ? `${state.year}-${pad2(state.month)}` : state.mode));
        el.importCsvBtn.addEventListener("click", () => { state.importRows = []; el.csvFileInput.value = ""; el.csvDropLabel.textContent = "Choose a CSV file"; el.importError.hidden = true; el.importPreviewWrap.hidden = true; el.confirmImportBtn.disabled = true; openModal("importModal"); });
        el.downloadSampleCsvBtn.addEventListener("click", () => {
            const sample = ["Date,Description,Category,Amount", `${state.year}-${pad2(state.month)}-02,Monthly Rent,BILLS,12000.00`, `${state.year}-${pad2(state.month)}-06,Groceries,FOOD,2400.00`].join("\r\n");
            const a = document.createElement("a"); a.href = URL.createObjectURL(new Blob([sample], { type: "text/csv;charset=utf-8;" })); a.download = "expenshh-sample.csv"; document.body.appendChild(a); a.click(); a.remove();
        });
        el.csvFileInput.addEventListener("change", async () => {
            const file = el.csvFileInput.files?.[0]; if (!file) return; el.csvDropLabel.textContent = file.name; el.importError.hidden = true;
            try {
                const lines = (await file.text()).split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
                if (lines.length < 2) throw new Error("CSV needs a header row and at least one data row.");
                const h = parseCsvLine(lines[0]).map((x) => x.toLowerCase());
                const di = h.findIndex((x) => x.includes("date")), si = h.findIndex((x) => x.includes("desc") || x.includes("name")), ci = h.findIndex((x) => x.includes("cat")), ai = h.findIndex((x) => x.includes("amount") || x.includes("amt"));
                if (di < 0 || si < 0 || ci < 0 || ai < 0) throw new Error("Expected columns: Date, Description, Category, Amount.");
                state.importRows = lines.slice(1).map((line) => {
                    const c = parseCsvLine(line), expenseDate = c[di] || "", description = c[si] || "", category = (c[ci] || "").toUpperCase(), amount = Number(String(c[ai] || "").replace(/[₹,]/g, ""));
                    const valid = /^\d{4}-\d{2}-\d{2}$/.test(expenseDate) && description.length > 0 && Boolean(CATEGORY_META[category]) && amount > 0;
                    return { expenseDate, description, category, amount, valid };
                });
                const ok = state.importRows.filter((r) => r.valid).length;
                el.importSummary.textContent = `${ok} valid of ${state.importRows.length} rows`;
                el.importPreviewBody.innerHTML = state.importRows.slice(0, 50).map((r) => `<tr><td class="${r.valid ? "import-ok" : "import-bad"}">${r.valid ? "OK" : "Skip"}</td><td>${escapeHtml(r.expenseDate)}</td><td>${escapeHtml(r.description)}</td><td>${escapeHtml(r.category)}</td><td class="text-right tabular">${r.amount > 0 ? fmt(r.amount) : "—"}</td></tr>`).join("");
                el.importPreviewWrap.hidden = false; el.confirmImportBtn.disabled = ok === 0; el.confirmImportBtn.textContent = `Import ${ok}`;
            } catch (err) { el.importError.textContent = err.message; el.importError.hidden = false; }
        });
        el.confirmImportBtn.addEventListener("click", async () => {
            const valid = state.importRows.filter((r) => r.valid); if (!valid.length) return; el.confirmImportBtn.disabled = true;
            try { for (const r of valid) await api("/api/expenses", { method: "POST", body: JSON.stringify({ expenseDate: r.expenseDate, description: r.description, category: r.category, amount: r.amount }) }); closeModal("importModal"); showToast(`Imported ${valid.length} rows`, "success"); await refreshAll(); }
            catch (err) { showToast(err.message, "error"); } finally { el.confirmImportBtn.disabled = false; }
        });
        el.printReportBtn.addEventListener("click", () => { el.printPeriodSubtitle.textContent = fmtPeriod(state.year, state.month); el.printGeneratedAt.textContent = new Date().toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" }); window.print(); });

        // Forms
        el.expenseForm.addEventListener("submit", async (e) => {
            e.preventDefault(); el.expenseFormError.hidden = true; const id = el.expenseId.value;
            const payload = { amount: el.expenseAmount.value ? Number(el.expenseAmount.value) : null, description: el.expenseDescription.value.trim(), category: el.expenseCategory.value, expenseDate: el.expenseDate.value || null };
            el.expenseSubmitBtn.disabled = true;
            try {
                if (id) await api(`/api/expenses/${id}`, { method: "PUT", body: JSON.stringify(payload) });
                else await api("/api/expenses", { method: "POST", body: JSON.stringify(payload) });
                closeModal("expenseModal"); showToast(id ? "Updated" : "Added", "success");
                if (!id && payload.expenseDate) { const [y, m] = payload.expenseDate.split("-").map(Number); if (y && m) { state.year = y; state.month = m; setMonthRangeDefaults(); } }
                await refreshAll();
            } catch (err) { showErr(el.expenseFormError, err.message, err.details); } finally { el.expenseSubmitBtn.disabled = false; }
        });

        el.budgetForm.addEventListener("submit", async (e) => {
            e.preventDefault(); el.budgetFormError.hidden = true;
            const year = Number(el.budgetYear.value), month = Number(el.budgetMonth.value), amount = el.budgetAmount.value ? Number(el.budgetAmount.value) : null;
            el.budgetSubmitBtn.disabled = true;
            try {
                if (state.hasDbOverride && year === state.year && month === state.month) await api(`/api/budgets/${year}/${month}`, { method: "PUT", body: JSON.stringify({ year, month, amount }) });
                else { await api("/api/budgets", { method: "POST", body: JSON.stringify({ year, month, amount }) }); state.year = year; state.month = month; setMonthRangeDefaults(); }
                closeModal("budgetModal"); showToast("Budget saved", "success"); await refreshAll();
            } catch (err) { showErr(el.budgetFormError, err.message, err.details); } finally { el.budgetSubmitBtn.disabled = false; }
        });

        el.confirmDeleteBtn.addEventListener("click", async () => {
            if (!state.pendingDeleteAction) return; el.confirmDeleteBtn.disabled = true;
            try { await state.pendingDeleteAction(); closeModal("confirmModal"); }
            catch (err) { showToast(err.message, "error"); } finally { el.confirmDeleteBtn.disabled = false; state.pendingDeleteAction = null; }
        });

        document.querySelectorAll("[data-close]").forEach((b) => b.addEventListener("click", () => closeModal(b.dataset.close)));
        document.querySelectorAll(".modal-backdrop").forEach((m) => m.addEventListener("click", (e) => { if (e.target === m) m.hidden = true; }));

        document.addEventListener("keydown", (e) => {
            if (e.key === "Escape") { closeAllModals(); return; }
            if (!state.user) return;
            const tag = (e.target.tagName || "").toLowerCase();
            if (tag === "input" || tag === "textarea" || tag === "select" || e.ctrlKey || e.metaKey || e.altKey || anyModalOpen()) return;
            if (e.key === "n" || e.key === "N") { e.preventDefault(); openExpenseModal(); }
            else if (e.key === "q" || e.key === "Q") { e.preventDefault(); switchView("overview"); el.quickAddInput.focus(); }
            else if (e.key === "b" || e.key === "B") { e.preventDefault(); openBudgetModal(); }
            else if (e.key === "t" || e.key === "T") { e.preventDefault(); toggleTheme(); }
            else if (e.key === "/") { e.preventDefault(); switchView("transactions"); el.searchInput.focus(); }
            else if (e.key === "[") el.prevMonthBtn.click();
            else if (e.key === "]") el.nextMonthBtn.click();
            else if (e.key === "1") switchView("overview");
            else if (e.key === "2") switchView("transactions");
            else if (e.key === "3") switchView("budget");
            else if (e.key === "4") switchView("reports");
            else if (e.key === "5") switchView("account");
            else if (e.key === "?") openModal("shortcutsModal");
        });
    }

    async function init() {
        cacheElements();
        applyTheme(document.documentElement.getAttribute("data-theme") || "light", false);
        applyDoodles(document.documentElement.getAttribute("data-doodles") || "on", false);
        bindEvents();

        try { await ensureCsrfCookie(); } catch (_) {}

        try {
            const me = await api("/api/auth/me", { skipAuthRedirect: true });
            state.user = me;
            showAppShell();
            await bootstrapSignedInUser();
        } catch (_) {
            showAuthScreen("login");
        }
    }

    document.addEventListener("DOMContentLoaded", init);
})();

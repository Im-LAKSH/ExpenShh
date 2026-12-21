(function () {
    try {
        var savedTheme = localStorage.getItem("expencc-theme");
        var theme = savedTheme || (window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light");
        document.documentElement.setAttribute("data-theme", theme);
        var savedDoodles = localStorage.getItem("expencc-doodles");
        if (savedDoodles === "off") {
            document.documentElement.setAttribute("data-doodles", "off");
        }
    } catch (e) {}
})();

document.addEventListener("DOMContentLoaded", () => {
    const toggle = document.querySelector("[data-menu-toggle]");
    const sidebar = document.getElementById("sidebar");
    if (!toggle || !sidebar) return;

    const shell = document.querySelector(".app-shell");
    const overlay = document.createElement("button");
    overlay.type = "button";
    overlay.className = "sidebar-overlay";
    overlay.setAttribute("aria-label", "Cerrar menu de navegacion");
    shell?.insertBefore(overlay, sidebar.nextSibling);

    const iconPaths = {
        usuarios: "M16 20v-1a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v1m7-8a4 4 0 1 0 0-8 4 4 0 0 0 0 8m7-7a4 4 0 0 1 0 8m1 3h3v-1a4 4 0 0 0-3-3.9",
        academico: "m3 8 9-5 9 5-9 5-9-5m3 2v5.5c3.8 2.8 8.2 2.8 12 0V10m3-2v7",
        inscripciones: "M6 3h12v18H6zM9 8h6m-6 4h6m-6 4h4M9 2v3m6-3v3",
        reportes: "M4 20V11m6 9V4m6 16v-7m6 7H2",
        grupos: "M16 20v-1a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v1m7-8a4 4 0 1 0 0-8 4 4 0 0 0 0 8m7-7a4 4 0 0 1 0 8m1 3h3v-1a4 4 0 0 0-3-3.9",
        sesiones: "M4 5h16v16H4zM8 3v4m8-4v4M4 10h16m-11 4h2m3 0h2m-7 4h2",
        asistencia: "m5 12 4 4L19 6m2 6a9 9 0 1 1-2.64-6.36",
        perfil: "M20 21a8 8 0 0 0-16 0m8-10a4 4 0 1 0 0-8 4 4 0 0 0 0 8",
    };
    sidebar.querySelectorAll(".side-link").forEach((link) => {
        const key = link.getAttribute("href")?.slice(1);
        if (!key || !iconPaths[key]) return;
        const icon = document.createElement("span");
        icon.className = "nav-icon";
        icon.setAttribute("aria-hidden", "true");
        const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
        svg.setAttribute("viewBox", "0 0 24 24");
        const path = document.createElementNS("http://www.w3.org/2000/svg", "path");
        path.setAttribute("d", iconPaths[key]);
        svg.append(path);
        icon.append(svg);
        link.prepend(icon);
    });

    const setOpen = (open) => {
        sidebar.classList.toggle("is-open", open);
        overlay.classList.toggle("is-visible", open && window.innerWidth <= 819);
        document.body.classList.toggle("navigation-open", open && window.innerWidth <= 819);
        toggle.setAttribute("aria-expanded", String(open));
        toggle.setAttribute("aria-label", open ? "Cerrar menu" : "Abrir menu");
    };

    toggle.addEventListener("click", () => {
        setOpen(!sidebar.classList.contains("is-open"));
    });

    overlay.addEventListener("click", () => setOpen(false));
    sidebar.querySelectorAll(".side-link").forEach((link) => {
        link.addEventListener("click", () => {
            if (window.innerWidth <= 819) setOpen(false);
        });
    });

    document.addEventListener("click", (event) => {
        if (window.innerWidth <= 819 && sidebar.classList.contains("is-open")
                && !sidebar.contains(event.target) && !toggle.contains(event.target)
                && !overlay.contains(event.target)) {
            setOpen(false);
        }
    });

    document.addEventListener("keydown", (event) => {
        if (event.key === "Escape" && sidebar.classList.contains("is-open")) {
            setOpen(false);
            toggle.focus();
        }
    });

    window.addEventListener("resize", () => {
        if (window.innerWidth > 819) {
            setOpen(false);
        }
    });
});

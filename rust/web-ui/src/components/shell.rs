use leptos::prelude::*;

use crate::i18n::{exp_label, format_speed, nav_label, tr};
use crate::icons::{
    ICON_ALERT, ICON_BELL, ICON_CHECK, ICON_CHEVRON_DOWN, ICON_CLOSE, ICON_MENU, ICON_POWER,
    ICON_SERVER, ICON_SIDEBAR, NavIcon, UiIcon,
};
use crate::models::{Language, NavTab, ThemeMode};
use crate::state::AppState;

const QUICK_TABS: [NavTab; 5] = [
    NavTab::Dashboard,
    NavTab::Files,
    NavTab::Docker,
    NavTab::Storage,
    NavTab::Settings,
];

struct NavSection {
    vi: &'static str,
    en: &'static str,
    tabs: &'static [NavTab],
}

const NAV_SECTIONS: &[NavSection] = &[
    NavSection {
        vi: "Tổng quan",
        en: "Overview",
        tabs: &[NavTab::Dashboard, NavTab::Monitor, NavTab::Reports],
    },
    NavSection {
        vi: "Lưu trữ & Tệp",
        en: "Storage & Files",
        tabs: &[NavTab::Files, NavTab::Storage, NavTab::Permissions],
    },
    NavSection {
        vi: "Ứng dụng & Dịch vụ",
        en: "Apps & Services",
        tabs: &[
            NavTab::Docker,
            NavTab::Download,
            NavTab::Packages,
            NavTab::Services,
        ],
    },
    NavSection {
        vi: "Mạng & Bảo mật",
        en: "Network & Security",
        tabs: &[
            NavTab::Traffic,
            NavTab::Snmp,
            NavTab::ReverseProxy,
            NavTab::Firewall,
        ],
    },
    NavSection {
        vi: "Hệ thống & AI",
        en: "System & AI",
        tabs: &[
            NavTab::Notifications,
            NavTab::Terminal,
            NavTab::Mcp,
            NavTab::Settings,
        ],
    },
];

const fn bottom_nav_label(lang: Language, tab: NavTab) -> &'static str {
    match (lang, tab) {
        (Language::Vi, NavTab::Dashboard) => "Tổng quan",
        (Language::En, NavTab::Dashboard) => "Home",
        (Language::Vi, NavTab::Files) => "Tệp",
        (Language::En, NavTab::Files) => "Files",
        (_, NavTab::Docker) => "Docker",
        (Language::Vi, NavTab::Storage) => "Ổ đĩa",
        (Language::En, NavTab::Storage) => "Disks",
        (Language::Vi, NavTab::Settings) => "Cài đặt",
        (Language::En, NavTab::Settings) => "Settings",
        _ => nav_label(lang, tab),
    }
}

#[component]
pub fn Sidebar() -> impl IntoView {
    let state = expect_context::<AppState>();

    let render_grouped_nav = move |rail_only_desktop: bool| {
        NAV_SECTIONS
            .iter()
            .map(move |sec| {
                view! {
                    <div class="mb-2.5">
                        {if rail_only_desktop {
                            view! { <div class="my-1.5 mx-2 border-t hig-separator-border" /> }.into_any()
                        } else {
                            view! {
                                <div class="hidden lg:block px-3 pt-1.5 pb-1 text-[11px] font-semibold uppercase tracking-wider hig-label-tertiary">
                                    {move || tr(state.language.get(), sec.vi, sec.en)}
                                </div>
                            }.into_any()
                        }}
                        <div class="space-y-0.5">
                            {sec.tabs
                                .iter()
                                .copied()
                                .map(move |tab| {
                                    let is_active = move || state.active_tab.get() == tab;
                                    let cls = move || {
                                        let align = if rail_only_desktop {
                                            "justify-center px-2"
                                        } else {
                                            "justify-center lg:justify-start px-2 lg:px-3"
                                        };
                                        if is_active() {
                                            format!("w-full flex items-center gap-2.5 py-1.5 text-[13px] cursor-pointer hig-nav-item-active {align}")
                                        } else {
                                            format!("w-full flex items-center gap-2.5 py-1.5 text-[13px] cursor-pointer hig-nav-item {align}")
                                        }
                                    };
                                    view! {
                                        <button
                                            type="button"
                                            class=cls
                                            aria-current=move || if is_active() { Some("page") } else { None }
                                            on:click=move |_| state.set_tab(tab)
                                            title=move || nav_label(state.language.get(), tab)
                                        >
                                            <NavIcon tab=tab active=is_active() />
                                            <Show when=move || !rail_only_desktop>
                                                <span class="hidden lg:inline truncate">
                                                    {move || nav_label(state.language.get(), tab)}
                                                </span>
                                            </Show>
                                        </button>
                                    }
                                })
                                .collect_view()}
                        </div>
                    </div>
                }
            })
            .collect_view()
    };

    let render_drawer_nav = move || {
        NAV_SECTIONS
            .iter()
            .map(move |sec| {
                view! {
                    <div class="mb-4">
                        <div class="px-3 pb-1.5 text-[11px] font-semibold uppercase tracking-wider hig-label-tertiary">
                            {move || tr(state.language.get(), sec.vi, sec.en)}
                        </div>
                        <div class="hig-grouped-list">
                            {sec.tabs
                                .iter()
                                .copied()
                                .map(move |tab| {
                                    let is_active = move || state.active_tab.get() == tab;
                                    let cls = move || {
                                        if is_active() {
                                            "w-full flex items-center gap-3 px-3.5 py-2.5 min-h-[44px] text-[15px] cursor-pointer hig-grouped-row bg-[var(--hig-accent-tint)] hig-accent-text font-semibold"
                                        } else {
                                            "w-full flex items-center gap-3 px-3.5 py-2.5 min-h-[44px] text-[15px] cursor-pointer hig-grouped-row hig-label-primary hover:bg-[var(--hig-fill-tertiary)]"
                                        }
                                    };
                                    view! {
                                        <button
                                            type="button"
                                            class=cls
                                            aria-current=move || if is_active() { Some("page") } else { None }
                                            on:click=move |_| state.set_tab(tab)
                                        >
                                            <NavIcon tab=tab active=is_active() />
                                            <span class="truncate">{move || nav_label(state.language.get(), tab)}</span>
                                        </button>
                                    }
                                })
                                .collect_view()}
                        </div>
                    </div>
                }
            })
            .collect_view()
    };

    view! {
        <>
            // Foldable/Tablet Liquid Glass Rail (76px at sm..lg) -> Convertible Liquid Glass Sidebar (264px at lg+)
            <aside class=move || {
                let lg_width = if state.is_sidebar_collapsed.get() {
                    "w-[76px]"
                } else {
                    "w-[76px] lg:w-[264px]"
                };
                format!(
                    "hidden sm:flex flex-col shrink-0 my-2.5 ml-2.5 rounded-[22px] hig-glass pl-safe overflow-hidden transition-all duration-200 {lg_width}"
                )
            }>
                // Top brand header
                <div class="h-14 px-3 lg:px-3.5 flex items-center justify-center lg:justify-between border-b hig-separator-border shrink-0">
                    <div class="flex items-center gap-2.5 min-w-0">
                        <img src="/logo.svg" alt="DSM Helper" class="w-8 h-8 rounded-[10px] shrink-0 shadow-xs" />
                        <Show when=move || !state.is_sidebar_collapsed.get()>
                            <div class="hidden lg:block min-w-0">
                                <div class="text-[14px] font-bold tracking-tight truncate">"DSM Helper"</div>
                                <div class="text-[11px] font-medium hig-label-secondary truncate">"Synology Manager"</div>
                            </div>
                        </Show>
                    </div>
                    <Show when=move || !state.is_sidebar_collapsed.get()>
                        <button
                            type="button"
                            on:click=move |_| state.toggle_language()
                            class="hidden lg:inline-flex items-center justify-center px-2 py-1 rounded-lg bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] text-[11px] font-semibold hig-label-primary cursor-pointer"
                            title=move || tr(state.language.get(), "Chuyển ngôn ngữ", "Switch language")
                        >
                            {move || state.language.get().code().to_uppercase()}
                        </button>
                    </Show>
                </div>

                // Connection / NAS Switcher summary card at top (never pinned at bottom)
                <div class="px-2.5 py-2.5 border-b hig-separator-border shrink-0">
                    {move || {
                        let sess = state.session.get();
                        let lang = state.language.get();
                        let collapsed = state.is_sidebar_collapsed.get();
                        let dot_cls = if sess.is_connected {
                            "w-2.5 h-2.5 rounded-full bg-[var(--hig-green)] shrink-0"
                        } else {
                            "w-2.5 h-2.5 rounded-full bg-[var(--hig-label-tertiary)] shrink-0"
                        };
                        let label = if sess.is_demo {
                            format!("Demo • {}", sess.host)
                        } else if sess.is_connected {
                            sess.host.clone()
                        } else {
                            tr(lang, "Chưa kết nối", "Disconnected").to_string()
                        };
                        let title_attr = label.clone();
                        view! {
                            <button
                                type="button"
                                on:click=move |_| state.is_login_modal_open.set(true)
                                class="w-full flex items-center justify-center lg:justify-between gap-2 px-2.5 py-2 rounded-xl bg-[var(--hig-fill-tertiary)] hover:bg-[var(--hig-fill-secondary)] text-xs font-medium cursor-pointer transition-colors"
                                title=title_attr
                            >
                                <span class="flex items-center gap-2 min-w-0">
                                    <span class=dot_cls />
                                    <Show when=move || !collapsed>
                                        <span class="hidden lg:inline truncate hig-label-primary">{label.clone()}</span>
                                    </Show>
                                </span>
                                <Show when=move || !collapsed>
                                    <span class="hidden lg:inline hig-label-tertiary">
                                        <UiIcon d=ICON_CHEVRON_DOWN class="w-3.5 h-3.5" />
                                    </span>
                                </Show>
                            </button>
                        }
                    }}
                </div>

                // Grouped Navigation (max 2 hierarchy levels)
                <nav
                    aria-label="Primary"
                    class="flex-1 overflow-y-auto px-2 py-2.5 no-scrollbar"
                >
                    {move || render_grouped_nav(state.is_sidebar_collapsed.get())}
                </nav>
            </aside>

            // Mobile & Tablet Liquid Glass Slide-Over Sheet
            <Show when=move || state.is_mobile_drawer_open.get()>
                <div class="fixed inset-0 z-50 lg:hidden flex" role="dialog" aria-modal="true" aria-label="Navigation">
                    <div
                        class="fixed inset-0 bg-black/45 backdrop-blur-xs"
                        on:click=move |_| state.is_mobile_drawer_open.set(false)
                    />
                    <aside class="relative z-10 w-[312px] max-w-[86vw] h-full hig-glass-sheet rounded-r-[28px] flex flex-col pl-safe overflow-hidden">
                        <div class="h-14 px-4 pt-safe flex items-center justify-between border-b hig-separator-border shrink-0">
                            <div class="flex items-center gap-2.5">
                                <img src="/logo.svg" alt="DSM Helper" class="w-8 h-8 rounded-[10px]" />
                                <div>
                                    <div class="text-[15px] font-bold tracking-tight">"DSM Helper"</div>
                                    <div class="text-[11px] hig-label-secondary">"Synology NAS"</div>
                                </div>
                            </div>
                            <button
                                type="button"
                                aria-label="Close navigation"
                                on:click=move |_| state.is_mobile_drawer_open.set(false)
                                class="w-11 h-11 flex items-center justify-center rounded-full bg-[var(--hig-fill-secondary)] hig-label-primary cursor-pointer"
                            >
                                <UiIcon d=ICON_CLOSE class="w-4 h-4" />
                            </button>
                        </div>

                        <div class="flex-1 overflow-y-auto p-3.5 no-scrollbar space-y-4">
                            // Appearance & Language Segmented Controls inside drawer
                            <div class="hig-card p-3 space-y-2.5">
                                <div class="flex items-center justify-between gap-2">
                                    <span class="text-xs font-semibold hig-label-secondary">
                                        {move || tr(state.language.get(), "Ngôn ngữ", "Language")}
                                    </span>
                                    <div class="hig-segmented text-xs">
                                        <button
                                            type="button"
                                            on:click=move |_| state.set_language(Language::Vi)
                                            class=move || if state.language.get() == Language::Vi { "px-3 py-1 hig-segmented-active cursor-pointer" } else { "px-3 py-1 hig-segmented-item cursor-pointer" }
                                        >
                                            "VI"
                                        </button>
                                        <button
                                            type="button"
                                            on:click=move |_| state.set_language(Language::En)
                                            class=move || if state.language.get() == Language::En { "px-3 py-1 hig-segmented-active cursor-pointer" } else { "px-3 py-1 hig-segmented-item cursor-pointer" }
                                        >
                                            "EN"
                                        </button>
                                    </div>
                                </div>
                                <div class="flex items-center justify-between gap-2">
                                    <span class="text-xs font-semibold hig-label-secondary">
                                        {move || tr(state.language.get(), "Giao diện", "Theme")}
                                    </span>
                                    <div class="hig-segmented text-xs">
                                        {[(ThemeMode::System, "Auto"), (ThemeMode::Light, "Light"), (ThemeMode::Dark, "Dark")]
                                            .into_iter()
                                            .map(|(m, lbl)| {
                                                view! {
                                                    <button
                                                        type="button"
                                                        on:click=move |_| state.set_theme(m)
                                                        class=move || if state.theme.get() == m { "px-2.5 py-1 hig-segmented-active cursor-pointer" } else { "px-2.5 py-1 hig-segmented-item cursor-pointer" }
                                                    >
                                                        {lbl}
                                                    </button>
                                                }
                                            })
                                            .collect_view()}
                                    </div>
                                </div>
                            </div>

                            <nav aria-label="Mobile Navigation">
                                {render_drawer_nav}
                            </nav>
                        </div>
                    </aside>
                </div>
            </Show>
        </>
    }
}

#[component]
pub fn Header() -> impl IntoView {
    let state = expect_context::<AppState>();

    view! {
        <header class="sticky top-0 z-30 shrink-0 hig-glass-bar pwa-wco-top">
            <div class="h-14 px-3 sm:px-5 lg:px-7 flex items-center justify-between gap-2">
                <a
                    href="#main-content"
                    class="sr-only focus:not-sr-only focus:px-3 focus:py-1.5 hig-btn-primary text-xs"
                >
                    "Skip to main content"
                </a>

                <div class="flex items-center gap-2 sm:gap-3 min-w-0">
                    // Drawer trigger (<1024px: Phone, Foldable, Tablet Portrait)
                    <button
                        type="button"
                        aria-label="Menu"
                        on:click=move |_| state.is_mobile_drawer_open.set(true)
                        class="lg:hidden w-10 h-10 flex items-center justify-center rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] hig-label-primary cursor-pointer shrink-0"
                    >
                        <UiIcon d=ICON_MENU class="w-[18px] h-[18px]" />
                    </button>

                    // Sidebar collapse toggle (>=1024px)
                    <button
                        type="button"
                        aria-label="Toggle sidebar"
                        on:click=move |_| state.is_sidebar_collapsed.update(|c| *c = !*c)
                        class="hidden lg:flex w-9 h-9 items-center justify-center rounded-xl bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] hig-label-primary cursor-pointer shrink-0"
                    >
                        <UiIcon d=ICON_SIDEBAR class="w-[17px] h-[17px]" />
                    </button>

                    <div class="min-w-0">
                        <h1 class="text-[17px] sm:text-[18px] font-bold tracking-tight leading-tight truncate">
                            {move || nav_label(state.language.get(), state.active_tab.get())}
                        </h1>
                        <div class="text-[11px] hig-label-secondary truncate hidden sm:block">
                            {move || {
                                let sess = state.session.get();
                                if sess.is_demo {
                                    format!("Demo DS920+ • {}", sess.host)
                                } else if sess.is_connected {
                                    format!(
                                        "{} • {}@{}",
                                        state.system_info.get().map(|s| s.model).unwrap_or_else(|| "Synology".to_string()),
                                        sess.account,
                                        sess.host
                                    )
                                } else {
                                    tr(state.language.get(), "Chưa kết nối NAS", "Not connected").to_string()
                                }
                            }}
                        </div>
                    </div>
                </div>

                <div class="flex items-center gap-1.5 sm:gap-2 shrink-0">
                    // Live telemetry pill (xl+ desktop)
                    <Show when=move || state.session.get().is_connected && state.utilization.get().is_some()>
                        {move || {
                            let u = state.utilization.get().unwrap_or_default();
                            view! {
                                <div class="hidden xl:flex items-center gap-2.5 px-3 py-1.5 rounded-full bg-[var(--hig-fill-secondary)] border hig-separator-border text-xs font-medium hig-tabular">
                                    <span>{format!("CPU {:.0}%", u.cpu_total)}</span>
                                    <span class="opacity-35">"·"</span>
                                    <span>{format!("RAM {:.0}%", u.ram_percent)}</span>
                                    <span class="opacity-35">"·"</span>
                                    <span class="hig-accent-text">{format!("↓ {}", format_speed(u.net_rx_bps))}</span>
                                </div>
                            }
                        }}
                    </Show>

                    // NAS Profile Switcher Popover (sm+)
                    <div class="relative hidden sm:block">
                        <button
                            type="button"
                            on:click=move |_| state.is_nas_switcher_open.update(|o| *o = !*o)
                            class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] text-xs font-semibold hig-label-primary cursor-pointer"
                            aria-expanded=move || state.is_nas_switcher_open.get()
                        >
                            <UiIcon d=ICON_SERVER class="w-3.5 h-3.5 hig-accent-text" />
                            <span>"NAS"</span>
                            <UiIcon d=ICON_CHEVRON_DOWN class="w-3.5 h-3.5 hig-label-tertiary" />
                        </button>

                        <Show when=move || state.is_nas_switcher_open.get()>
                            <div
                                class="fixed inset-0 z-40"
                                on:click=move |_| state.is_nas_switcher_open.set(false)
                            />
                            <div class="absolute right-0 mt-2 w-64 hig-glass-sheet rounded-[18px] p-2 z-50 space-y-1">
                                <div class="px-2.5 py-1 text-[11px] font-semibold uppercase tracking-wider hig-label-tertiary">
                                    {move || tr(state.language.get(), "Thiết bị đã lưu", "Saved NAS Profiles")}
                                </div>
                                {move || {
                                    let profiles = state.saved_profiles.get();
                                    let active_host = state.dsm_config.get().host;
                                    let is_conn = state.session.get().is_connected;
                                    profiles
                                        .into_iter()
                                        .map(move |prof| {
                                            let is_sel = prof.host == active_host && is_conn;
                                            let label = prof.label.clone();
                                            view! {
                                                <button
                                                    type="button"
                                                    on:click=move |_| {
                                                        state.dsm_config.update(|c| {
                                                            c.host = prof.host.clone();
                                                            c.port = prof.port;
                                                            c.https = prof.https;
                                                            c.account = prof.account.clone();
                                                        });
                                                        state.is_nas_switcher_open.set(false);
                                                        state.is_login_modal_open.set(true);
                                                    }
                                                    class="w-full flex items-center justify-between gap-2 px-2.5 py-2 rounded-xl hover:bg-[var(--hig-fill-secondary)] text-xs font-medium text-left cursor-pointer"
                                                >
                                                    <span class="truncate">{label}</span>
                                                    <Show when=move || is_sel>
                                                        <span class="w-2 h-2 rounded-full bg-[var(--hig-green)] shrink-0" />
                                                    </Show>
                                                </button>
                                            }
                                        })
                                        .collect_view()
                                }}
                                <div class="pt-1 mt-1 border-t hig-separator-border">
                                    <button
                                        type="button"
                                        on:click=move |_| {
                                            state.is_nas_switcher_open.set(false);
                                            state.is_login_modal_open.set(true);
                                        }
                                        class="w-full px-2.5 py-2 rounded-xl text-xs font-semibold hig-accent-text hover:bg-[var(--hig-accent-tint)] text-left cursor-pointer"
                                    >
                                        {move || tr(state.language.get(), "+ Thêm / Kết nối NAS...", "+ Add / Connect NAS...")}
                                    </button>
                                </div>
                            </div>
                        </Show>
                    </div>

                    // Experience Mode (lg+)
                    <button
                        type="button"
                        on:click=move |_| state.toggle_experience()
                        class="hidden lg:inline-flex items-center px-3 py-1.5 rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] text-xs font-semibold hig-label-primary cursor-pointer"
                    >
                        {move || exp_label(state.language.get(), state.experience_mode.get())}
                    </button>

                    // Notifications Bell
                    <button
                        type="button"
                        on:click=move |_| state.set_tab(NavTab::Notifications)
                        class="relative w-10 h-10 sm:w-9 sm:h-9 flex items-center justify-center rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] hig-label-primary cursor-pointer"
                        aria-label="Notifications"
                    >
                        <UiIcon d=ICON_BELL class="w-[17px] h-[17px]" />
                        <Show when={move || state.unread_notifications() > 0}>
                            <span class="absolute -top-0.5 -right-0.5 min-w-[18px] h-[18px] px-1 rounded-full bg-[var(--hig-red)] text-white text-[11px] font-bold flex items-center justify-center hig-tabular">
                                {move || state.unread_notifications()}
                            </span>
                        </Show>
                    </button>

                    // Power Control (sm+ when connected)
                    <Show when=move || state.session.get().is_connected>
                        <button
                            type="button"
                            on:click=move |_| state.is_power_modal_open.set(true)
                            class="hidden sm:flex w-9 h-9 items-center justify-center rounded-full bg-[var(--hig-red-tint)] text-[var(--hig-red)] hover:opacity-85 cursor-pointer"
                            title="Power"
                            aria-label="Power"
                        >
                            <UiIcon d=ICON_POWER class="w-[17px] h-[17px]" />
                        </button>
                    </Show>

                    // Connect / Account Primary Pill
                    <button
                        type="button"
                        on:click=move |_| state.is_login_modal_open.set(true)
                        class="px-3.5 py-2 sm:py-1.5 rounded-full hig-btn-primary text-xs font-semibold cursor-pointer"
                    >
                        {move || {
                            let sess = state.session.get();
                            let lang = state.language.get();
                            if sess.is_demo {
                                "Demo".to_string()
                            } else if sess.is_connected {
                                sess.account
                            } else {
                                tr(lang, "Kết nối", "Connect").to_string()
                            }
                        }}
                    </button>
                </div>
            </div>
        </header>
    }
}

#[component]
pub fn BottomNav() -> impl IntoView {
    let state = expect_context::<AppState>();

    view! {
        <nav
            aria-label="Mobile Bottom Navigation"
            class="sm:hidden fixed bottom-0 inset-x-0 z-40 pointer-events-none px-3 pb-[max(0.65rem,env(safe-area-inset-bottom))]"
        >
            <div class="pointer-events-auto max-w-md mx-auto hig-glass-pill rounded-[28px] p-1.5 grid grid-cols-5 gap-1">
                {QUICK_TABS
                    .iter()
                    .copied()
                    .map(|tab| {
                        let is_active = move || state.active_tab.get() == tab;
                        let cls = move || {
                            if is_active() {
                                "flex flex-col items-center justify-center min-h-[48px] px-1 py-1 hig-tab-item-active cursor-pointer"
                            } else {
                                "flex flex-col items-center justify-center min-h-[48px] px-1 py-1 hig-tab-item cursor-pointer"
                            }
                        };
                        view! {
                            <button
                                type="button"
                                class=cls
                                aria-current=move || if is_active() { Some("page") } else { None }
                                on:click=move |_| state.set_tab(tab)
                            >
                                <NavIcon tab=tab active=is_active() class="w-[19px] h-[19px] shrink-0" />
                                <span class="text-[11px] font-medium mt-0.5 leading-tight text-center truncate max-w-full">
                                    {move || bottom_nav_label(state.language.get(), tab)}
                                </span>
                            </button>
                        }
                    })
                    .collect_view()}
            </div>
        </nav>
    }
}

#[component]
pub fn AuthRequiredGate(tab: NavTab) -> impl IntoView {
    let state = expect_context::<AppState>();

    view! {
        <div class="min-h-[62vh] flex items-center justify-center py-6">
            <div class="max-w-xl w-full hig-card p-6 sm:p-8 text-center">
                <div class="w-16 h-16 mx-auto mb-5 rounded-[18px] bg-[var(--hig-accent-tint)] hig-accent-text flex items-center justify-center">
                    <NavIcon tab=tab active=true class="w-7 h-7" />
                </div>
                <h2 class="text-xl sm:text-2xl font-bold tracking-tight mb-2">
                    {move || nav_label(state.language.get(), tab)}
                </h2>
                <p class="text-[15px] sm:text-sm hig-label-secondary mb-7 leading-relaxed max-w-md mx-auto">
                    {move || tr(
                        state.language.get(),
                        "Kết nối Synology NAS của bạn hoặc bật Chế độ Demo DS920+ để xem thông số và quản trị trực tiếp.",
                        "Connect your Synology NAS or activate DS920+ Demo Mode to explore live telemetry and controls.",
                    )}
                </p>
                <div class="flex flex-col sm:flex-row gap-3 justify-center">
                    <button
                        type="button"
                        on:click=move |_| state.is_login_modal_open.set(true)
                        class="flex-1 sm:flex-initial px-6 py-3 hig-btn-primary text-[15px] sm:text-sm cursor-pointer"
                    >
                        {move || tr(state.language.get(), "Đăng nhập Synology NAS", "Sign in to Synology NAS")}
                    </button>
                    <button
                        type="button"
                        on:click=move |_| state.enter_demo_mode()
                        class="flex-1 sm:flex-initial px-6 py-3 hig-btn-secondary text-[15px] sm:text-sm cursor-pointer"
                    >
                        {move || tr(state.language.get(), "Thử nghiệm Demo (DS920+)", "Try Demo NAS (DS920+)")}
                    </button>
                </div>
            </div>
        </div>
    }
}

#[component]
pub fn ToastBanner() -> impl IntoView {
    let state = expect_context::<AppState>();

    view! {
        <Show when=move || state.toast.get().is_some()>
            {move || {
                let (msg, ok) = state.toast.get().unwrap_or_default();
                let icon_d = if ok { ICON_CHECK } else { ICON_ALERT };
                let icon_cls = if ok {
                    "w-4 h-4 shrink-0 text-[var(--hig-green)]"
                } else {
                    "w-4 h-4 shrink-0 text-[var(--hig-red)]"
                };
                view! {
                    <div
                        class="fixed bottom-[148px] inset-x-3 sm:inset-x-auto sm:bottom-6 sm:left-1/2 sm:-translate-x-1/2 z-[60] max-w-md mx-auto hig-glass-pill rounded-full px-4 py-2.5 flex items-center gap-2.5 text-xs sm:text-sm font-semibold hig-label-primary"
                        role="status"
                        aria-live="polite"
                    >
                        <UiIcon d=icon_d class=icon_cls />
                        <span class="truncate flex-1">{msg}</span>
                        <button
                            type="button"
                            aria-label="Dismiss notification"
                            on:click=move |_| state.toast.set(None)
                            class="p-1 rounded-full hover:bg-[var(--hig-fill-secondary)] hig-label-secondary cursor-pointer"
                        >
                            <UiIcon d=ICON_CLOSE class="w-3.5 h-3.5" />
                        </button>
                    </div>
                }
            }}
        </Show>
    }
}

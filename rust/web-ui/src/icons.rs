use leptos::prelude::*;

use crate::models::{NavTab, TrafficConnection};

#[component]
pub fn NavIcon(
    tab: NavTab,
    #[prop(default = false)] active: bool,
    #[prop(default = "w-[18px] h-[18px] shrink-0")] class: &'static str,
) -> impl IntoView {
    let d = match tab {
        NavTab::Dashboard => "M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z",
        NavTab::Monitor => "M3 12h3l2-5 4 10 3-7 2 2h4",
        NavTab::Snmp => "M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2zm0 5a5 5 0 1 1-5 5",
        NavTab::Traffic => {
            "M2 12h20M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"
        }
        NavTab::Files => {
            "M3 7v10a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-6l-2-2H5a2 2 0 0 0-2 2z"
        }
        NavTab::Permissions => "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10zm-3-9l2 2 4-4",
        NavTab::Docker => {
            "M4 13h16v4a4 4 0 0 1-4 4H8a4 4 0 0 1-4-4v-4zm3-4h3v3H7V9zm4 0h3v3h-3V9zm4-4h3v3h-3V5z"
        }
        NavTab::Download => "M12 3v12m0 0l-4-4m4 4l4-4M4 19h16",
        NavTab::Storage => {
            "M4 6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6zm0 8a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-4z"
        }
        NavTab::Packages => "M12 2l8 4.5v11L12 22l-8-4.5v-11L12 2zm0 20V12m0 0l8-4.5M12 12L4 7.5",
        NavTab::Services => {
            "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zm7-3l2-1-1-3-2 1a7 7 0 0 0-1.7-1.7L17 5l-3-1-1 2a7 7 0 0 0-2 0L10 4 7 5l.7 2.3A7 7 0 0 0 6 9L4 8l-1 3 2 1a7 7 0 0 0 0 2l-2 1 1 3 2-1"
        }
        NavTab::ReverseProxy => "M7 7h10v4H7V7zm0 6h6v4H7v-4zm10 2l3 2-3 2",
        NavTab::Firewall => "M12 2l7 4v6c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6l7-4z",
        NavTab::Notifications => {
            "M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9zm-4.5 13a1.5 1.5 0 0 1-3 0"
        }
        NavTab::Reports => {
            "M9 17v-6m4 6V7m4 10v-3M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2z"
        }
        NavTab::Terminal => "M4 17l6-5-6-5m8 11h8",
        NavTab::Mcp => {
            "M12 3l1.9 4.6L18.5 9l-4.6 1.9L12 15.5l-1.9-4.6L5.5 9l4.6-1.4L12 3zM5 18l1 2 2 1-2 1-1 2-1-2-2-1 2-1 1-2z"
        }
        NavTab::Settings => "M12 6V4m0 2a2 2 0 1 0 0 4m0-4a2 2 0 1 1 0 4m-6 8a2 2 0 1 0 0-4m0 4a2 2 0 1 1 0-4m0 4v2m0-6V4m6 6v10m6-2a2 2 0 1 0 0-4m0 4a2 2 0 1 1 0-4m0 4v2m0-6V4",
    };

    let sw = if active { "2.2" } else { "1.8" };

    view! {
        <svg class=class viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width=sw stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d=d />
        </svg>
    }
}

#[component]
pub fn UiIcon(
    d: &'static str,
    #[prop(default = "w-4 h-4 shrink-0")] class: &'static str,
) -> impl IntoView {
    view! {
        <svg class=class viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d=d />
        </svg>
    }
}

pub const ICON_MENU: &str = "M4 6h16M4 12h16M4 18h16";
pub const ICON_SIDEBAR: &str = "M3 5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5zm6-2v18";
pub const ICON_BELL: &str = "M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9zm-4.3 13a2 2 0 0 1-3.4 0";
pub const ICON_POWER: &str = "M12 2v10M18.4 6.6a9 9 0 1 1-12.8 0";
pub const ICON_CLOSE: &str = "M18 6L6 18M6 6l12 12";
pub const ICON_SPARKLES: &str = "M12 3l1.9 4.6L18.5 9l-4.6 1.9L12 15.5l-1.9-4.6L5.5 9l4.6-1.4L12 3z";
pub const ICON_CHEVRON_DOWN: &str = "M6 9l6 6 6-6";
pub const ICON_CHEVRON_RIGHT: &str = "M9 6l6 6-6 6";
pub const ICON_FOLDER: &str = "M3 7v10a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-6l-2-2H5a2 2 0 0 0-2 2z";
pub const ICON_FILE: &str = "M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8zM14 2v6h6";
pub const ICON_PLUS: &str = "M12 5v14M5 12h14";
pub const ICON_REFRESH: &str = "M23 4v6h-6M1 20v-6h6M3.5 9a9 9 0 0 1 14.8-3.4L23 10M1 14l4.7 4.4A9 9 0 0 0 20.5 15";
pub const ICON_SERVER: &str = "M2 4a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V4zm0 10a2 2 0 0 1 2-2h16a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2v-4zm4-8h.01M6 16h.01";
pub const ICON_BOLT: &str = "M13 2L3 14h9l-1 8 10-12h-9l1-8z";
pub const ICON_COPY: &str = "M9 9h10a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H9a2 2 0 0 1-2-2V11a2 2 0 0 1 2-2zm-4 6H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1";
pub const ICON_SHIELD: &str = "M12 2l7 4v6c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6l7-4z";
pub const ICON_CHECK: &str = "M20 6L9 17l-5-5";
pub const ICON_ALERT: &str = "M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0zM12 9v4M12 17h.01";

#[component]
pub fn Sparkline(
    values: Vec<f64>,
    #[prop(default = "var(--hig-accent)")] stroke_color: &'static str,
    #[prop(default = 100.0)] max_val: f64,
) -> impl IntoView {
    let safe_max = if max_val <= 1.0 { 1.0 } else { max_val };
    let pts: Vec<f64> = if values.len() < 2 {
        let v = values.first().copied().unwrap_or(0.0);
        vec![v, v]
    } else {
        values
    };
    let n = (pts.len() - 1) as f64;
    let w = 260.0_f64;
    let h = 64.0_f64;

    let mut line_pts = Vec::with_capacity(pts.len());
    for (i, v) in pts.iter().enumerate() {
        let x = ((i as f64) / n) * w;
        let ratio = (v / safe_max).clamp(0.0, 1.0);
        let y = h - ratio * (h - 10.0) - 5.0;
        line_pts.push(format!("{x:.1},{y:.1}"));
    }
    let poly_str = line_pts.join(" ");
    let area_str = format!("0,{h:.1} {poly_str} {w:.1},{h:.1}");

    view! {
        <svg class="w-full h-16 overflow-visible" viewBox="0 0 260 64" preserveAspectRatio="none" aria-hidden="true">
            <polygon points=area_str fill=stroke_color fill-opacity="0.14" />
            <polyline
                points=poly_str
                fill="none"
                stroke=stroke_color
                stroke-width="2.4"
                stroke-linecap="round"
                stroke-linejoin="round"
            />
        </svg>
    }
}

#[component]
pub fn RadialGauge(
    percent: f64,
    label: String,
    #[prop(default = "var(--hig-accent)")] stroke_color: &'static str,
) -> impl IntoView {
    let clamped = percent.clamp(0.0, 100.0);
    let r = 36.0_f64;
    let c = 2.0 * std::f64::consts::PI * r;
    let offset = c * (1.0 - clamped / 100.0);
    let pct_text = format!("{:.0}%", clamped);

    view! {
        <div class="flex flex-col items-center justify-center">
            <div class="relative w-24 h-24">
                <svg class="w-24 h-24 -rotate-90" viewBox="0 0 88 88" aria-hidden="true">
                    <circle
                        cx="44"
                        cy="44"
                        r="36"
                        fill="none"
                        stroke="var(--hig-fill-secondary)"
                        stroke-width="8"
                    />
                    <circle
                        cx="44"
                        cy="44"
                        r="36"
                        fill="none"
                        stroke=stroke_color
                        stroke-width="8"
                        stroke-linecap="round"
                        stroke-dasharray=format!("{c:.1}")
                        stroke-dashoffset=format!("{offset:.1}")
                    />
                </svg>
                <div class="absolute inset-0 flex items-center justify-center text-lg font-bold hig-label-primary hig-tabular">
                    {pct_text}
                </div>
            </div>
            <span class="mt-2 text-xs font-medium hig-label-secondary text-center">
                {label}
            </span>
        </div>
    }
}

#[component]
pub fn DataFlowGraph(connections: Vec<TrafficConnection>) -> impl IntoView {
    let top: Vec<TrafficConnection> = connections.into_iter().take(6).collect();
    let count = top.len().max(1);

    view! {
        <div class="w-full hig-card p-4 overflow-hidden">
            <div class="flex flex-wrap items-center justify-between gap-2 mb-3">
                <h3 class="text-sm font-semibold hig-label-primary">"Live Traffic Topology"</h3>
                <div class="flex flex-wrap items-center gap-3 text-[11px] hig-label-secondary">
                    <span class="inline-flex items-center gap-1.5">
                        <span class="w-2 h-2 rounded-full bg-[var(--hig-green)]" />
                        "Outbound"
                    </span>
                    <span class="inline-flex items-center gap-1.5">
                        <span class="w-2 h-2 rounded-full bg-[var(--hig-accent)]" />
                        "Inbound"
                    </span>
                    <span class="inline-flex items-center gap-1.5">
                        <span class="w-2 h-2 rounded-full bg-[var(--hig-red)]" />
                        "Alert"
                    </span>
                </div>
            </div>
            <svg class="w-full h-56" viewBox="0 0 600 220" aria-label="Synology NAS Traffic Topology">
                <defs>
                    <radialGradient id="nasGlow" cx="50%" cy="50%" r="50%">
                        <stop offset="0%" stop-color="var(--hig-accent)" stop-opacity="0.22" />
                        <stop offset="100%" stop-color="var(--hig-accent)" stop-opacity="0" />
                    </radialGradient>
                </defs>
                <circle cx="105" cy="110" r="68" fill="url(#nasGlow)" />
                {top
                    .into_iter()
                    .enumerate()
                    .map(|(i, conn)| {
                        let y = if count == 1 {
                            110.0
                        } else {
                            28.0 + (i as f64) * (164.0 / ((count - 1) as f64))
                        };
                        let stroke = if conn.is_suspicious {
                            "var(--hig-red)"
                        } else if conn.direction == "inbound" {
                            "var(--hig-accent)"
                        } else {
                            "var(--hig-green)"
                        };
                        let path_d = format!("M 140 110 C 255 110, 310 {y:.0}, 418 {y:.0}");
                        let title = format!("{} {}:{}", conn.flag_emoji, conn.remote_ip, conn.remote_port);
                        let sub = format!("{} • {}", conn.process_name, conn.direction);
                        view! {
                            <g>
                                <path
                                    d=path_d
                                    fill="none"
                                    stroke=stroke
                                    stroke-width="2"
                                    stroke-dasharray="5 4"
                                    stroke-opacity="0.8"
                                />
                                <circle cx="422" cy=format!("{y:.0}") r="5" fill=stroke />
                                <text
                                    x="434"
                                    y=format!("{:.0}", y - 2.0)
                                    fill="var(--hig-label)"
                                    font-size="11"
                                    font-weight="600"
                                >
                                    {title}
                                </text>
                                <text
                                    x="434"
                                    y=format!("{:.0}", y + 11.0)
                                    fill="var(--hig-label-secondary)"
                                    font-size="10.5"
                                >
                                    {sub}
                                </text>
                            </g>
                        }
                    })
                    .collect_view()}
                <circle cx="105" cy="110" r="35" fill="var(--hig-bg-card)" stroke="var(--hig-accent)" stroke-width="2.5" />
                <text x="105" y="106" text-anchor="middle" fill="var(--hig-label)" font-size="12" font-weight="700">
                    "Synology"
                </text>
                <text x="105" y="122" text-anchor="middle" fill="var(--hig-accent)" font-size="11" font-weight="600">
                    "NAS Core"
                </text>
            </svg>
        </div>
    }
}

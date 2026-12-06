use leptos::prelude::*;
use serde_json::Value;

use crate::api;
use crate::i18n::{format_bytes, format_speed, tr};
use crate::icons::{DataFlowGraph, ICON_ALERT, ICON_COPY, ICON_REFRESH, RadialGauge, UiIcon};
use crate::mock_data::{self, MCP_TOOLS_CATALOG};
use crate::models::{GeoIpDetail, SnmpDevice, SnmpInterfaceItem};
use crate::state::{AppState, copy_to_clipboard, trigger_html_download};

#[component]
pub fn NetworkTrafficTab() -> impl IntoView {
    let state = expect_context::<AppState>();
    let (def_sum, def_conns) = mock_data::demo_traffic_fallback();
    let summary = RwSignal::new(def_sum);
    let connections = RwSignal::new(def_conns);
    let search = RwSignal::new(String::new());
    let selected_geo = RwSignal::new(Option::<GeoIpDetail>::None);
    let busy = RwSignal::new(false);

    let refresh_traffic = move || {
        let sess = state.session.get_untracked();
        let cfg = state.dsm_config.get_untracked();
        busy.set(true);
        leptos::task::spawn_local(async move {
            if let Ok((sum, conns)) = api::fetch_traffic(Some(&sess), Some(&cfg)).await {
                summary.set(sum);
                if !conns.is_empty() {
                    connections.set(conns);
                }
            }
            busy.set(false);
        });
    };

    Effect::new(move |_| {
        refresh_traffic();
    });

    view! {
        <div class="space-y-4">
            <div class="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
                {move || {
                    let s = summary.get();
                    view! {
                        <>
                            <div class="hig-card p-4">
                                <div class="text-xs hig-label-secondary">"Active Sockets"</div>
                                <div class="text-2xl font-bold mt-1.5 hig-tabular">{s.total_connections}</div>
                            </div>
                            <div class="hig-card p-4">
                                <div class="text-xs hig-label-secondary">"Outbound Speed"</div>
                                <div class="text-2xl font-bold text-[var(--hig-green)] mt-1.5 hig-tabular">{format_speed(s.current_outbound_speed)}</div>
                            </div>
                            <div class="hig-card p-4">
                                <div class="text-xs hig-label-secondary">"Inbound Speed"</div>
                                <div class="text-2xl font-bold hig-accent-text mt-1.5 hig-tabular">{format_speed(s.current_inbound_speed)}</div>
                            </div>
                            <div class="hig-card p-4">
                                <div class="text-xs hig-label-secondary">"Suspicious Alerts"</div>
                                <div class="text-2xl font-bold text-[var(--hig-red)] mt-1.5 hig-tabular">{s.suspicious_count}</div>
                            </div>
                        </>
                    }
                }}
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                <div class="lg:col-span-2">
                    {move || view! { <DataFlowGraph connections=connections.get() /> }}
                </div>
                <div class="hig-card p-4 sm:p-5 space-y-3">
                    <div class="flex items-center justify-between">
                        <h3 class="text-[15px] font-bold tracking-tight">"Top Countries (GeoIP)"</h3>
                        <button
                            type="button"
                            on:click=move |_| refresh_traffic()
                            class="inline-flex items-center gap-1.5 px-3 py-1.5 hig-btn-secondary text-xs cursor-pointer"
                        >
                            <UiIcon d=ICON_REFRESH class="w-3.5 h-3.5" />
                            <span>{move || if busy.get() { "..." } else { "Refresh" }}</span>
                        </button>
                    </div>
                    {move || summary.get().top_countries.into_iter().take(6).map(|c| {
                        view! {
                            <div class="space-y-1.5 text-xs">
                                <div class="flex justify-between">
                                    <span class="font-semibold">{format!("{} {}", c.flag_emoji, c.country_name)}</span>
                                    <span class="hig-label-secondary hig-tabular">{format!("{}% · {}", c.percent_outbound, format_bytes(c.outbound_bytes))}</span>
                                </div>
                                <div class="h-1.5 rounded-full bg-[var(--hig-fill-secondary)] overflow-hidden">
                                    <div class="h-full bg-[var(--hig-accent)] rounded-full" style=format!("width: {}%", c.percent_outbound.min(100)) />
                                </div>
                            </div>
                        }
                    }).collect_view()}
                </div>
            </div>

            <div class="hig-card p-4 sm:p-5 space-y-3">
                <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
                    <h3 class="text-[15px] font-bold tracking-tight">"Live Connections"</h3>
                    <input
                        type="text"
                        prop:value=move || search.get()
                        on:input=move |ev| search.set(event_target_value(&ev))
                        placeholder="Filter IP, process, country..."
                        class="px-3.5 py-2 hig-input text-xs w-full sm:w-64"
                    />
                </div>

                // Mobile Grouped List (<sm)
                <div class="sm:hidden hig-grouped-list">
                    {move || {
                        let q = search.get().to_lowercase();
                        connections.get().into_iter().filter(|c| {
                            q.is_empty()
                                || c.remote_ip.to_lowercase().contains(&q)
                                || c.process_name.to_lowercase().contains(&q)
                                || c.country_name.to_lowercase().contains(&q)
                        }).take(40).map(|c| {
                            let ip = c.remote_ip.clone();
                            view! {
                                <div class="hig-grouped-row p-3.5 flex items-center justify-between gap-2">
                                    <div class="min-w-0">
                                        <div class="font-mono text-xs font-bold truncate hig-tabular">{format!("{}:{}", c.remote_ip, c.remote_port)}</div>
                                        <div class="text-xs hig-label-secondary truncate">{format!("{} {} · {}", c.flag_emoji, c.country_name, c.process_name)}</div>
                                    </div>
                                    <button
                                        type="button"
                                        on:click=move |_| {
                                            let target = ip.clone();
                                            leptos::task::spawn_local(async move {
                                                match api::fetch_geoip(&target).await {
                                                    Ok(d) => selected_geo.set(Some(d)),
                                                    Err(e) => state.show_toast(e, false),
                                                }
                                            });
                                        }
                                        class="px-3 py-1.5 rounded-full bg-[var(--hig-accent-tint)] hig-accent-text text-xs font-semibold shrink-0 cursor-pointer"
                                    >
                                        "Inspect"
                                    </button>
                                </div>
                            }
                        }).collect_view()
                    }}
                </div>

                // Desktop/Tablet Table (sm+)
                <div class="hidden sm:block overflow-x-auto">
                    <table class="w-full text-left text-xs">
                        <thead class="hig-label-secondary border-b hig-separator-border">
                            <tr>
                                <th class="py-2.5 pr-3 font-semibold">"Remote IP"</th>
                                <th class="py-2.5 pr-3 font-semibold">"Country / ISP"</th>
                                <th class="py-2.5 pr-3 font-semibold">"Process"</th>
                                <th class="py-2.5 pr-3 font-semibold">"State"</th>
                                <th class="py-2.5 font-semibold">"GeoIP"</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y hig-separator-border">
                            {move || {
                                let q = search.get().to_lowercase();
                                connections.get().into_iter().filter(|c| {
                                    q.is_empty()
                                        || c.remote_ip.to_lowercase().contains(&q)
                                        || c.process_name.to_lowercase().contains(&q)
                                        || c.country_name.to_lowercase().contains(&q)
                                }).take(40).map(|c| {
                                    let ip = c.remote_ip.clone();
                                    view! {
                                        <tr class="hover:bg-[var(--hig-fill-tertiary)]">
                                            <td class="py-2.5 pr-3 font-mono font-semibold whitespace-nowrap hig-tabular">{format!("{}:{}", c.remote_ip, c.remote_port)}</td>
                                            <td class="py-2.5 pr-3 whitespace-nowrap">{format!("{} {} ({})", c.flag_emoji, c.country_name, c.isp)}</td>
                                            <td class="py-2.5 pr-3 font-medium whitespace-nowrap">{c.process_name}</td>
                                            <td class="py-2.5 pr-3 whitespace-nowrap hig-label-secondary">{c.state}</td>
                                            <td class="py-2.5 whitespace-nowrap">
                                                <button
                                                    type="button"
                                                    on:click=move |_| {
                                                        let target = ip.clone();
                                                        leptos::task::spawn_local(async move {
                                                            match api::fetch_geoip(&target).await {
                                                                Ok(d) => selected_geo.set(Some(d)),
                                                                Err(e) => state.show_toast(e, false),
                                                            }
                                                        });
                                                    }
                                                    class="px-3 py-1 rounded-full bg-[var(--hig-accent-tint)] hig-accent-text font-semibold cursor-pointer"
                                                >
                                                    "Inspect IP"
                                                </button>
                                            </td>
                                        </tr>
                                    }
                                }).collect_view()
                            }}
                        </tbody>
                    </table>
                </div>
            </div>

            <Show when=move || selected_geo.get().is_some()>
                {move || {
                    let g = selected_geo.get().unwrap_or_default();
                    view! {
                        <div class="hig-card-elevated p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs">
                            <div>
                                <div class="font-bold text-sm">
                                    {format!("{} {} — {}", g.flag_emoji.unwrap_or_default(), g.ip, g.country_name.unwrap_or_default())}
                                </div>
                                <div class="hig-label-secondary mt-0.5">
                                    {format!("ISP: {} · Reverse DNS: {}", g.isp.unwrap_or_default(), g.reverse_dns.unwrap_or_default())}
                                </div>
                            </div>
                            <button type="button" on:click=move |_| selected_geo.set(None) class="px-3.5 py-1.5 hig-btn-secondary cursor-pointer self-start sm:self-auto">"Close"</button>
                        </div>
                    }
                }}
            </Show>
        </div>
    }
}

#[component]
pub fn SnmpTab() -> impl IntoView {
    let state = expect_context::<AppState>();
    let devices = RwSignal::new(mock_data::demo_snmp_devices());
    let interfaces = RwSignal::new(Vec::<SnmpInterfaceItem>::new());
    let last_query_json = RwSignal::new(Option::<String>::None);
    let new_name = RwSignal::new(String::new());
    let new_host = RwSignal::new(String::new());
    let new_comm = RwSignal::new("public".to_string());

    let poll_device = move |id: String, host: String, port: u16, comm: String| {
        leptos::task::spawn_local(async move {
            match api::snmp_query_basic(&host, port, &comm).await {
                Ok(val) => {
                    let cpu = val.pointer("/results/cpu/value").and_then(Value::as_f64);
                    let ram = val.pointer("/results/ram/value").and_then(Value::as_f64);
                    let ping = val.pointer("/results/ping/value").and_then(Value::as_u64);
                    devices.update(|l| {
                        if let Some(d) = l.iter_mut().find(|x| x.id == id) {
                            d.status = "up".to_string();
                            d.cpu_pct = cpu.or(d.cpu_pct);
                            d.ram_pct = ram.or(d.ram_pct);
                            d.ping_ms = ping;
                        }
                    });
                    last_query_json.set(serde_json::to_string_pretty(&val).ok());
                    state.show_toast(format!("Polled SNMP device {host}"), true);
                }
                Err(e) => state.show_toast(e, false),
            }
        });
    };

    view! {
        <div class="space-y-4">
            <div class="hig-card p-4 flex flex-wrap gap-2 text-xs">
                <input type="text" prop:value=move || new_name.get() on:input=move |ev| new_name.set(event_target_value(&ev)) placeholder="Device Label" class="px-3.5 py-2 hig-input flex-1 sm:flex-none" />
                <input type="text" prop:value=move || new_host.get() on:input=move |ev| new_host.set(event_target_value(&ev)) placeholder="IP / Hostname" class="px-3.5 py-2 hig-input flex-1 sm:flex-none" />
                <input type="text" prop:value=move || new_comm.get() on:input=move |ev| new_comm.set(event_target_value(&ev)) placeholder="public" class="px-3.5 py-2 hig-input w-28" />
                <button
                    type="button"
                    on:click=move |_| {
                        let n = new_name.get_untracked().trim().to_string();
                        let h = new_host.get_untracked().trim().to_string();
                        let c = new_comm.get_untracked().trim().to_string();
                        if n.is_empty() || h.is_empty() { return; }
                        devices.update(|l| l.push(SnmpDevice {
                            id: format!("dev_{}", l.len() + 10),
                            name: n,
                            host: h,
                            port: 161,
                            version: "v2c".to_string(),
                            community: c,
                            status: "unknown".to_string(),
                            cpu_pct: None,
                            ram_pct: None,
                            uptime_text: "Ready".to_string(),
                            ping_ms: None,
                        }));
                        new_name.set(String::new());
                        new_host.set(String::new());
                    }
                    class="px-4 py-2 hig-btn-primary cursor-pointer"
                >
                    "+ Add Target"
                </button>
            </div>

            <div class="hig-fold-split">
                {move || devices.get().into_iter().map(|d| {
                    let id = d.id.clone();
                    let h1 = d.host.clone();
                    let h2 = d.host.clone();
                    let c1 = d.community.clone();
                    let c2 = d.community.clone();
                    let port = d.port;
                    view! {
                        <div class="hig-card p-4 space-y-2.5 text-xs">
                            <div class="flex items-start justify-between gap-2">
                                <div class="min-w-0">
                                    <div class="text-sm font-bold truncate">{d.name}</div>
                                    <div class="hig-label-secondary font-mono truncate">{format!("{}:{} · {} ({})", d.host, d.port, d.version, d.community)}</div>
                                </div>
                                <span class="hig-badge hig-badge-green shrink-0">{d.status}</span>
                            </div>
                            <div class="hig-label-secondary hig-tabular">
                                {format!(
                                    "CPU: {} · RAM: {} · Ping: {}",
                                    d.cpu_pct.map(|x| format!("{x:.0}%")).unwrap_or_else(|| "—".to_string()),
                                    d.ram_pct.map(|x| format!("{x:.0}%")).unwrap_or_else(|| "—".to_string()),
                                    d.ping_ms.map(|p| format!("{p}ms")).unwrap_or_else(|| "—".to_string()),
                                )}
                            </div>
                            <div class="pt-2 border-t hig-separator-border flex gap-2">
                                <button
                                    type="button"
                                    on:click=move |_| poll_device(id.clone(), h1.clone(), port, c1.clone())
                                    class="px-3.5 py-1.5 hig-btn-primary cursor-pointer"
                                >
                                    "Poll Sensors"
                                </button>
                                <button
                                    type="button"
                                    on:click=move |_| {
                                        let host = h2.clone();
                                        let comm = c2.clone();
                                        leptos::task::spawn_local(async move {
                                            match api::snmp_discover(&host, port, &comm).await {
                                                Ok(ifaces) => interfaces.set(ifaces),
                                                Err(e) => state.show_toast(e, false),
                                            }
                                        });
                                    }
                                    class="px-3.5 py-1.5 hig-btn-secondary cursor-pointer"
                                >
                                    "Discover IFs"
                                </button>
                            </div>
                        </div>
                    }
                }).collect_view()}
            </div>

            <Show when=move || !interfaces.get().is_empty()>
                <div class="hig-card p-4 text-xs space-y-2">
                    <h4 class="font-bold text-sm">"Discovered Interfaces"</h4>
                    {move || interfaces.get().into_iter().map(|i| view! {
                        <div class="font-mono hig-label-secondary">{format!("#{} {} — {}", i.if_index, i.name, i.descr)}</div>
                    }).collect_view()}
                </div>
            </Show>

            <Show when=move || last_query_json.get().is_some()>
                <pre class="p-4 hig-terminal text-sky-300 text-xs font-mono overflow-x-auto">
                    {move || last_query_json.get().unwrap_or_default()}
                </pre>
            </Show>
        </div>
    }
}

#[component]
pub fn PermissionInspectorTab() -> impl IntoView {
    let state = expect_context::<AppState>();
    let folders = RwSignal::new(mock_data::demo_acl_folders());
    let audits = RwSignal::new(mock_data::demo_acl_audit());
    let selected_user = RwSignal::new("khoa".to_string());
    let selected_folder = RwSignal::new("/Backups".to_string());

    let effective_result = move || {
        let user = selected_user.get();
        let path = selected_folder.get();
        let folder = folders.get().into_iter().find(|f| f.path == path);
        let mut level = "Default (NA)".to_string();
        if let Some(f) = folder
            && let Some(e) = f
                .entries
                .into_iter()
                .find(|e| e.principal == user || e.principal == "Everyone")
        {
            level = e.level;
        }
        level
    };

    view! {
        <div class="space-y-4">
            <div class="hig-card p-4 sm:p-5 space-y-2.5">
                <h3 class="text-[15px] font-bold tracking-tight">
                    {move || tr(state.language.get(), "Kiểm toán & Cảnh báo Phân quyền ACL", "ACL Security Audit Findings")}
                </h3>
                {move || audits.get().into_iter().map(|a| {
                    let cls = if a.severity == "high" {
                        "p-3.5 rounded-2xl bg-[var(--hig-red-tint)] text-xs text-[var(--hig-red)] flex items-start gap-2.5"
                    } else {
                        "p-3.5 rounded-2xl bg-[var(--hig-orange-tint)] text-xs text-[var(--hig-orange)] flex items-start gap-2.5"
                    };
                    let msg = if state.language.get() == crate::models::Language::Vi { a.message_vi } else { a.message_en };
                    view! {
                        <div class=cls>
                            <UiIcon d=ICON_ALERT class="w-4 h-4 shrink-0 mt-0.5" />
                            <div>
                                <span class="font-bold font-mono">{format!("[{} · {}] ", a.folder, a.principal)}</span>
                                <span class="hig-label-primary">{msg}</span>
                            </div>
                        </div>
                    }
                }).collect_view()}
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                <div class="hig-card p-4 sm:p-5 space-y-3 text-xs">
                    <h3 class="text-[15px] font-bold tracking-tight">"Effective Permission Tester"</h3>
                    <select prop:value=move || selected_user.get() on:change=move |ev| selected_user.set(event_target_value(&ev)) class="w-full px-3.5 py-2 hig-input">
                        <option value="administrators">"administrators (Group)"</option>
                        <option value="khoa">"khoa (User)"</option>
                        <option value="backup_svc">"backup_svc (User)"</option>
                        <option value="guest">"guest (User)"</option>
                    </select>
                    <select prop:value=move || selected_folder.get() on:change=move |ev| selected_folder.set(event_target_value(&ev)) class="w-full px-3.5 py-2 hig-input">
                        <option value="/docker">"/docker"</option>
                        <option value="/Backups">"/Backups"</option>
                        <option value="/Media">"/Media"</option>
                    </select>
                    <div class="p-3.5 rounded-2xl bg-[var(--hig-accent-tint)] hig-accent-text font-bold">
                        {move || format!("Effective Access: {}", effective_result())}
                    </div>
                </div>

                <div class="lg:col-span-2 hig-card p-4 sm:p-5 space-y-3">
                    <h3 class="text-[15px] font-bold tracking-tight">"Shared Folder ACL Matrix"</h3>
                    {move || folders.get().into_iter().map(|f| {
                        view! {
                            <div class="hig-tile p-3.5 space-y-2 text-xs">
                                <div class="font-bold font-mono">{format!("{} (Owner: {})", f.path, f.owner)}</div>
                                <div class="flex flex-wrap gap-1.5">
                                    {f.entries.into_iter().map(|e| view! {
                                        <span class="px-2.5 py-1 hig-btn-secondary font-medium">
                                            {format!("{}: {}", e.principal, e.level)}
                                        </span>
                                    }).collect_view()}
                                </div>
                            </div>
                        }
                    }).collect_view()}
                </div>
            </div>
        </div>
    }
}

#[component]
pub fn ReportsTab() -> impl IntoView {
    let state = expect_context::<AppState>();
    let period = RwSignal::new("weekly".to_string());
    let report = RwSignal::new(Option::<Value>::None);
    let busy = RwSignal::new(false);

    let run_report = move || {
        busy.set(true);
        let p = period.get_untracked();
        let info = state
            .system_info
            .get_untracked()
            .unwrap_or_else(mock_data::demo_system_info);
        leptos::task::spawn_local(async move {
            match api::generate_report_summary(&p, &info.hostname, &info.model, &info.dsm_version)
                .await
            {
                Ok(val) => {
                    if !val["data"].is_null() {
                        report.set(Some(val["data"].clone()));
                    } else {
                        state.show_toast(val["error"].as_str().unwrap_or("Report error"), false);
                    }
                }
                Err(e) => state.show_toast(e, false),
            }
            busy.set(false);
        });
    };

    Effect::new(move |_| {
        run_report();
    });

    view! {
        <div class="space-y-4">
            <div class="hig-card p-4 flex flex-wrap items-center justify-between gap-2.5">
                <div class="hig-segmented text-xs">
                    {["weekly", "monthly"].into_iter().map(|p| {
                        let cls = move || if period.get() == p {
                            "px-3.5 py-2 hig-segmented-active cursor-pointer"
                        } else {
                            "px-3.5 py-2 hig-segmented-item cursor-pointer"
                        };
                        view! {
                            <button type="button" class=cls on:click=move |_| { period.set(p.to_string()); run_report(); }>
                                {if p == "weekly" { "Weekly" } else { "Monthly" }}
                            </button>
                        }
                    }).collect_view()}
                </div>
                <div class="flex gap-2 text-xs">
                    <button
                        type="button"
                        on:click=move |_| run_report()
                        class="px-3.5 py-2 hig-btn-secondary cursor-pointer"
                    >
                        {move || if busy.get() { "Generating..." } else { "Regenerate" }}
                    </button>
                    <button
                        type="button"
                        on:click=move |_| {
                            if let Some(rep) = report.get_untracked() {
                                leptos::task::spawn_local(async move {
                                    match api::export_report_html(&rep).await {
                                        Ok(html) => {
                                            trigger_html_download("kv-synology-report.html", &html);
                                            state.show_toast("Exported HTML operational report", true);
                                        }
                                        Err(e) => state.show_toast(e, false),
                                    }
                                });
                            }
                        }
                        class="px-3.5 py-2 hig-btn-primary cursor-pointer"
                    >
                        "Export HTML"
                    </button>
                </div>
            </div>

            <Show when=move || report.get().is_some()>
                {move || {
                    let r = report.get().unwrap_or(Value::Null);
                    let score = r.pointer("/healthScore/score").and_then(Value::as_f64).unwrap_or(92.0);
                    let grade = r.pointer("/healthScore/grade").and_then(Value::as_str).unwrap_or("A");
                    let status_text = r.pointer("/healthScore/statusText").and_then(Value::as_str).unwrap_or("Healthy");
                    let range_txt = format!("{} → {}", r["startDate"].as_str().unwrap_or("—"), r["endDate"].as_str().unwrap_or("—"));
                    let highlights: Vec<String> = r.pointer("/healthScore/summaryHighlights")
                        .and_then(Value::as_array)
                        .map(|arr| arr.iter().filter_map(|x| x.as_str().map(ToString::to_string)).collect())
                        .unwrap_or_default();

                    view! {
                        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                            <div class="hig-card p-6 flex flex-col items-center justify-center">
                                <RadialGauge percent=score label=format!("Grade {grade} · {status_text}") stroke_color="var(--hig-green)" />
                                <div class="mt-2 text-xs hig-label-secondary hig-tabular">{range_txt}</div>
                            </div>
                            <div class="lg:col-span-2 hig-card p-5 space-y-2.5">
                                <h3 class="text-[15px] font-bold tracking-tight">"Executive Highlights"</h3>
                                <ul class="space-y-1.5 text-xs hig-label-secondary list-disc pl-5">
                                    {highlights.into_iter().map(|h| view! { <li>{h}</li> }).collect_view()}
                                </ul>
                            </div>
                        </div>
                    }
                }}
            </Show>
        </div>
    }
}

#[component]
pub fn McpDocsTab() -> impl IntoView {
    let state = expect_context::<AppState>();
    let search = RwSignal::new(String::new());
    let mcp_cfg = r#"{
  "mcpServers": {
    "kv-synology": {
      "command": "/app/kv-synology-mcp",
      "env": {
        "DSM_HOST": "192.168.1.10",
        "DSM_PORT": "5001",
        "DSM_HTTPS": "true",
        "DSM_ACCOUNT": "admin",
        "DSM_PASSWORD": "your-password"
      }
    }
  }
}"#;

    view! {
        <div class="space-y-4">
            <div class="hig-card p-4 sm:p-5 space-y-3">
                <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-2.5">
                    <div>
                        <h3 class="text-[15px] font-bold tracking-tight">"Pure-Rust MCP Server (kv-synology-mcp · 43 Tools)"</h3>
                        <p class="text-xs hig-label-secondary mt-0.5">"Built with rmcp + russh over stdio JSON-RPC for Claude Desktop, Cursor & Antigravity"</p>
                    </div>
                    <button
                        type="button"
                        on:click=move |_| {
                            copy_to_clipboard(mcp_cfg);
                            state.show_toast("Copied MCP JSON configuration", true);
                        }
                        class="inline-flex items-center gap-1.5 px-3.5 py-2 hig-btn-primary text-xs cursor-pointer self-start sm:self-auto"
                    >
                        <UiIcon d=ICON_COPY class="w-3.5 h-3.5" />
                        <span>"Copy MCP JSON"</span>
                    </button>
                </div>
                <pre class="p-4 hig-terminal text-sky-300 text-xs font-mono overflow-x-auto">{mcp_cfg}</pre>
            </div>

            <div class="hig-card p-4 sm:p-5 space-y-3">
                <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-2.5">
                    <h3 class="text-[15px] font-bold tracking-tight">"43 Exposed DSM & SSH Tools"</h3>
                    <input
                        type="text"
                        prop:value=move || search.get()
                        on:input=move |ev| search.set(event_target_value(&ev))
                        placeholder="Search MCP tools..."
                        class="px-3.5 py-2 hig-input text-xs w-full sm:w-64"
                    />
                </div>
                <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-2.5 text-xs">
                    {move || {
                        let q = search.get().to_lowercase();
                        let lang = state.language.get();
                        MCP_TOOLS_CATALOG.iter().filter(|t| {
                            q.is_empty() || t.name.to_lowercase().contains(&q) || t.category.to_lowercase().contains(&q)
                        }).map(|t| {
                            let desc = if lang == crate::models::Language::Vi { t.summary_vi } else { t.summary_en };
                            view! {
                                <div class="hig-tile p-3.5">
                                    <div class="flex items-center justify-between gap-1.5 mb-1">
                                        <span class="font-mono font-bold hig-accent-text truncate">{t.name}</span>
                                        <span class="hig-badge hig-badge-neutral shrink-0">{t.category}</span>
                                    </div>
                                    <div class="hig-label-secondary">{desc}</div>
                                </div>
                            }
                        }).collect_view()
                    }}
                </div>
            </div>
        </div>
    }
}

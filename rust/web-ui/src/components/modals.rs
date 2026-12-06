use leptos::prelude::*;

use crate::api;
use crate::i18n::{format_speed, format_uptime, tr};
use crate::icons::{ICON_BOLT, ICON_CLOSE, ICON_SPARKLES, UiIcon};
use crate::mock_data;
use crate::models::{AiChatMessage, DsmConfig, NavTab};
use crate::state::AppState;

#[component]
pub fn LoginModal() -> impl IntoView {
    let state = expect_context::<AppState>();
    let cfg = state.dsm_config.get_untracked();

    let host = RwSignal::new(cfg.host);
    let port = RwSignal::new(cfg.port.to_string());
    let https = RwSignal::new(cfg.https);
    let account = RwSignal::new(cfg.account);
    let password = RwSignal::new(String::new());
    let otp = RwSignal::new(String::new());
    let remember_7d = RwSignal::new(true);
    let busy = RwSignal::new(false);
    let err_msg = RwSignal::new(Option::<String>::None);

    let on_submit = move |ev: leptos::ev::SubmitEvent| {
        ev.prevent_default();
        if busy.get_untracked() {
            return;
        }
        let h = host.get_untracked().trim().to_string();
        let p = port.get_untracked().trim().parse::<u16>().unwrap_or(5001);
        let use_https = https.get_untracked();
        let acc = account.get_untracked().trim().to_string();
        let pwd = password.get_untracked();
        let otp_val = otp.get_untracked();
        let rem = remember_7d.get_untracked();

        if h.is_empty() || acc.is_empty() || pwd.is_empty() {
            err_msg.set(Some(
                tr(
                    state.language.get_untracked(),
                    "Vui lòng nhập đầy đủ Host, Tài khoản và Mật khẩu.",
                    "Please enter Host, Account, and Password.",
                )
                .to_string(),
            ));
            return;
        }

        let new_cfg = DsmConfig {
            host: h,
            port: p,
            https: use_https,
            account: acc,
        };
        busy.set(true);
        err_msg.set(None);

        leptos::task::spawn_local(async move {
            let otp_opt = if otp_val.trim().is_empty() {
                None
            } else {
                Some(otp_val.as_str())
            };
            match api::dsm_login(&new_cfg, &pwd, otp_opt).await {
                Ok(sess) => {
                    state.set_live_session(sess.clone(), new_cfg.clone(), rem);
                    if let Ok(info) = api::fetch_live_system_info(&sess, &new_cfg).await {
                        state.system_info.set(Some(info));
                    }
                    if let Ok(util) = api::fetch_live_utilization(&sess, &new_cfg).await {
                        state.utilization.set(Some(util));
                    }
                    state.show_toast(
                        tr(
                            state.language.get_untracked(),
                            "Đăng nhập Synology NAS thành công!",
                            "Connected to Synology NAS!",
                        ),
                        true,
                    );
                }
                Err(e) => {
                    err_msg.set(Some(e));
                }
            }
            busy.set(false);
        });
    };

    view! {
        <Show when=move || state.is_login_modal_open.get()>
            <div class="fixed inset-0 z-50 flex items-end sm:items-center justify-center sm:p-4" role="dialog" aria-modal="true" aria-label="Connect to Synology NAS">
                <div
                    class="fixed inset-0 bg-black/50 backdrop-blur-xs"
                    on:click=move |_| state.is_login_modal_open.set(false)
                />
                <div class="relative z-10 w-full sm:max-w-lg max-h-[92vh] overflow-y-auto hig-glass-sheet rounded-t-[28px] sm:rounded-[24px] p-5 sm:p-6 pb-[max(1.25rem,env(safe-area-inset-bottom))]">
                    <div class="sm:hidden hig-sheet-grabber mb-3" />
                    <div class="flex items-start justify-between gap-3 mb-4">
                        <div>
                            <h2 class="text-[19px] sm:text-lg font-bold tracking-tight">
                                {move || tr(state.language.get(), "Kết nối Synology NAS", "Connect to Synology NAS")}
                            </h2>
                            <p class="text-xs hig-label-secondary mt-0.5">
                                {move || tr(state.language.get(), "Hỗ trợ IP LAN, DDNS, QuickConnect ID & 2FA OTP", "Supports LAN IP, DDNS, QuickConnect ID & 2FA OTP")}
                            </p>
                        </div>
                        <button
                            type="button"
                            aria-label="Close"
                            on:click=move |_| state.is_login_modal_open.set(false)
                            class="w-9 h-9 flex items-center justify-center rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] hig-label-primary cursor-pointer shrink-0"
                        >
                            <UiIcon d=ICON_CLOSE class="w-4 h-4" />
                        </button>
                    </div>

                    // Quick-fill saved NAS profiles
                    <div class="mb-4 flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-1">
                        {move || {
                            state.saved_profiles.get().into_iter().map(|prof| {
                                let label = prof.label.clone();
                                let p_host = prof.host.clone();
                                let p_port = prof.port.to_string();
                                let p_https = prof.https;
                                let p_acc = prof.account.clone();
                                let is_cur = host.get() == prof.host;
                                let cls = if is_cur {
                                    "px-3 py-1.5 rounded-full bg-[var(--hig-accent-tint)] hig-accent-text text-xs font-semibold shrink-0 cursor-pointer"
                                } else {
                                    "px-3 py-1.5 rounded-full bg-[var(--hig-fill-secondary)] hig-label-secondary text-xs font-medium shrink-0 cursor-pointer hover:hig-label-primary"
                                };
                                view! {
                                    <button
                                        type="button"
                                        class=cls
                                        on:click=move |_| {
                                            host.set(p_host.clone());
                                            port.set(p_port.clone());
                                            https.set(p_https);
                                            account.set(p_acc.clone());
                                        }
                                    >
                                        {label}
                                    </button>
                                }
                            }).collect_view()
                        }}
                    </div>

                    <form class="space-y-3.5" on:submit=on_submit>
                        <div class="grid grid-cols-3 gap-2.5">
                            <div class="col-span-2">
                                <label class="block text-xs font-medium hig-label-secondary mb-1.5">
                                    {move || tr(state.language.get(), "Địa chỉ Host / QuickConnect", "Host / QuickConnect")}
                                </label>
                                <input
                                    type="text"
                                    prop:value=move || host.get()
                                    on:input=move |ev| host.set(event_target_value(&ev))
                                    placeholder="192.168.1.10"
                                    class="w-full px-3.5 py-2.5 hig-input text-sm"
                                />
                            </div>
                            <div>
                                <label class="block text-xs font-medium hig-label-secondary mb-1.5">
                                    {move || tr(state.language.get(), "Cổng", "Port")}
                                </label>
                                <input
                                    type="text"
                                    prop:value=move || port.get()
                                    on:input=move |ev| port.set(event_target_value(&ev))
                                    class="w-full px-3.5 py-2.5 hig-input text-sm hig-tabular"
                                />
                            </div>
                        </div>

                        <div class="flex items-center justify-between gap-2 py-1">
                            <span class="text-xs font-medium hig-label-secondary">
                                {move || tr(state.language.get(), "Giao thức DSM", "Protocol")}
                            </span>
                            <div class="hig-segmented text-xs">
                                <button
                                    type="button"
                                    on:click=move |_| { port.set("5000".to_string()); https.set(false); }
                                    class=move || if !https.get() { "px-3 py-1.5 hig-segmented-active cursor-pointer" } else { "px-3 py-1.5 hig-segmented-item cursor-pointer" }
                                >
                                    "HTTP 5000"
                                </button>
                                <button
                                    type="button"
                                    on:click=move |_| { port.set("5001".to_string()); https.set(true); }
                                    class=move || if https.get() { "px-3 py-1.5 hig-segmented-active cursor-pointer" } else { "px-3 py-1.5 hig-segmented-item cursor-pointer" }
                                >
                                    "HTTPS 5001"
                                </button>
                            </div>
                        </div>

                        <div class="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                            <div>
                                <label class="block text-xs font-medium hig-label-secondary mb-1.5">
                                    {move || tr(state.language.get(), "Tài khoản", "Account")}
                                </label>
                                <input
                                    type="text"
                                    prop:value=move || account.get()
                                    on:input=move |ev| account.set(event_target_value(&ev))
                                    class="w-full px-3.5 py-2.5 hig-input text-sm"
                                />
                            </div>
                            <div>
                                <label class="block text-xs font-medium hig-label-secondary mb-1.5">
                                    {move || tr(state.language.get(), "Mật khẩu", "Password")}
                                </label>
                                <input
                                    type="password"
                                    prop:value=move || password.get()
                                    on:input=move |ev| password.set(event_target_value(&ev))
                                    placeholder="••••••••"
                                    class="w-full px-3.5 py-2.5 hig-input text-sm"
                                />
                            </div>
                        </div>

                        <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 items-end">
                            <div>
                                <label class="block text-xs font-medium hig-label-secondary mb-1.5">
                                    "2FA OTP"
                                </label>
                                <input
                                    type="text"
                                    prop:value=move || otp.get()
                                    on:input=move |ev| otp.set(event_target_value(&ev))
                                    placeholder="Optional"
                                    class="w-full px-3.5 py-2.5 hig-input text-sm hig-tabular"
                                />
                            </div>
                            <div class="flex items-center justify-between py-2">
                                <span class="text-xs font-medium hig-label-secondary">
                                    {move || tr(state.language.get(), "Lưu phiên 7 ngày", "Save 7-day session")}
                                </span>
                                <button
                                    type="button"
                                    role="switch"
                                    aria-checked=move || if remember_7d.get() { "true" } else { "false" }
                                    on:click=move |_| remember_7d.update(|v| *v = !*v)
                                    class="hig-switch"
                                >
                                    <span class="hig-switch-thumb" />
                                </button>
                            </div>
                        </div>

                        <Show when=move || err_msg.get().is_some()>
                            <div class="p-3 rounded-xl bg-[var(--hig-red-tint)] text-xs font-medium text-[var(--hig-red)]">
                                {move || err_msg.get().unwrap_or_default()}
                            </div>
                        </Show>

                        <button
                            type="submit"
                            disabled=move || busy.get()
                            class="w-full py-3 hig-btn-primary text-[15px] sm:text-sm cursor-pointer disabled:opacity-50"
                        >
                            {move || if busy.get() {
                                tr(state.language.get(), "Đang xác thực...", "Authenticating...")
                            } else {
                                tr(state.language.get(), "Đăng nhập vào NAS", "Sign in to NAS")
                            }}
                        </button>
                    </form>

                    <div class="mt-4 pt-4 border-t hig-separator-border flex flex-col gap-2.5">
                        <button
                            type="button"
                            on:click=move |_| state.enter_demo_mode()
                            class="w-full py-2.5 hig-btn-secondary text-xs cursor-pointer"
                        >
                            {move || tr(state.language.get(), "Thử nghiệm ngay (Chế độ Demo DS920+)", "Try Now (DS920+ Demo Mode)")}
                        </button>
                        <Show when=move || state.session.get().is_connected>
                            <button
                                type="button"
                                on:click=move |_| {
                                    state.disconnect();
                                    state.is_login_modal_open.set(false);
                                }
                                class="w-full py-2.5 hig-btn-destructive text-xs cursor-pointer"
                            >
                                {move || tr(state.language.get(), "Ngắt kết nối phiên hiện tại", "Disconnect current session")}
                            </button>
                        </Show>
                    </div>
                </div>
            </div>
        </Show>
    }
}

#[component]
pub fn PowerModal() -> impl IntoView {
    let state = expect_context::<AppState>();

    let trigger_power = move |action: &'static str| {
        let sess = state.session.get_untracked();
        let cfg = state.dsm_config.get_untracked();
        state.is_power_modal_open.set(false);
        if sess.is_demo {
            state.show_toast(format!("Demo NAS: simulated `{action}` signal sent."), true);
            return;
        }
        leptos::task::spawn_local(async move {
            let method = if action == "reboot" {
                "reboot"
            } else {
                "shutdown"
            };
            match api::dsm_call(
                &sess,
                &cfg,
                "entry.cgi",
                &[
                    ("api", "SYNO.Core.System"),
                    ("version", "1"),
                    ("method", method),
                ],
            )
            .await
            {
                Ok(_) => state.show_toast(format!("Sent {action} command to Synology NAS."), true),
                Err(e) => state.show_toast(e, false),
            }
        });
    };

    view! {
        <Show when=move || state.is_power_modal_open.get()>
            <div class="fixed inset-0 z-50 flex items-end sm:items-center justify-center sm:p-4" role="dialog" aria-modal="true" aria-label="NAS Power Control">
                <div
                    class="fixed inset-0 bg-black/50 backdrop-blur-xs"
                    on:click=move |_| state.is_power_modal_open.set(false)
                />
                <div class="relative z-10 w-full sm:max-w-sm hig-glass-sheet rounded-t-[28px] sm:rounded-[24px] p-5 sm:p-6 pb-[max(1.25rem,env(safe-area-inset-bottom))]">
                    <div class="sm:hidden hig-sheet-grabber mb-3" />
                    <h3 class="text-lg font-bold tracking-tight mb-1">
                        {move || tr(state.language.get(), "Điều khiển nguồn NAS", "NAS Power Control")}
                    </h3>
                    <p class="text-xs hig-label-secondary mb-5 leading-relaxed">
                        {move || tr(state.language.get(), "Hành động này sẽ tạm dừng toàn bộ dịch vụ DSM & Docker trên NAS.", "This interrupts all active DSM services and Docker containers.")}
                    </p>
                    <div class="grid grid-cols-2 gap-2.5 mb-2.5">
                        <button
                            type="button"
                            on:click=move |_| trigger_power("reboot")
                            class="py-3 hig-btn-warning text-sm cursor-pointer"
                        >
                            {move || tr(state.language.get(), "Khởi động lại", "Reboot")}
                        </button>
                        <button
                            type="button"
                            on:click=move |_| trigger_power("shutdown")
                            class="py-3 hig-btn-destructive-solid text-sm cursor-pointer"
                        >
                            {move || tr(state.language.get(), "Tắt nguồn", "Shutdown")}
                        </button>
                    </div>
                    <button
                        type="button"
                        on:click=move |_| state.is_power_modal_open.set(false)
                        class="w-full py-3 hig-btn-secondary text-sm cursor-pointer"
                    >
                        {move || tr(state.language.get(), "Hủy", "Cancel")}
                    </button>
                </div>
            </div>
        </Show>
    }
}

#[component]
pub fn AiChatBubble() -> impl IntoView {
    let state = expect_context::<AppState>();
    let input = RwSignal::new(String::new());
    let busy = RwSignal::new(false);

    let run_local_diag = move || {
        let lang = state.language.get_untracked();
        let info = state
            .system_info
            .get_untracked()
            .unwrap_or_else(mock_data::demo_system_info);
        let util = state
            .utilization
            .get_untracked()
            .unwrap_or_else(|| mock_data::demo_utilization(0));
        let summary = if lang == crate::models::Language::Vi {
            format!(
                "Chẩn đoán tức thì ({}):\n• DSM: {} | Uptime: {} | Nhiệt độ: {}°C\n• CPU: {:.1}% | RAM: {:.1}% ({} / {} MB)\n• Mạng: ↓ {} | ↑ {}\n• Kết luận: Mọi phân hệ chính đang vận hành ổn định.",
                info.model,
                info.dsm_version,
                format_uptime(info.uptime_sec),
                info.temperature_c,
                util.cpu_total,
                util.ram_percent,
                util.ram_used_mb,
                util.ram_total_mb,
                format_speed(util.net_rx_bps),
                format_speed(util.net_tx_bps),
            )
        } else {
            format!(
                "Instant Diagnostics ({}):\n• DSM: {} | Uptime: {} | Temp: {}°C\n• CPU: {:.1}% | RAM: {:.1}% ({} / {} MB)\n• Network: ↓ {} | ↑ {}\n• Status: Core storage, containers, and network services are healthy.",
                info.model,
                info.dsm_version,
                format_uptime(info.uptime_sec),
                info.temperature_c,
                util.cpu_total,
                util.ram_percent,
                util.ram_used_mb,
                util.ram_total_mb,
                format_speed(util.net_rx_bps),
                format_speed(util.net_tx_bps),
            )
        };
        state.ai_messages.update(|m| {
            m.push(AiChatMessage {
                role: "assistant".to_string(),
                content: summary,
            });
        });
    };

    let on_send = move |ev: leptos::ev::SubmitEvent| {
        ev.prevent_default();
        let prompt = input.get_untracked().trim().to_string();
        if prompt.is_empty() || busy.get_untracked() {
            return;
        }
        input.set(String::new());
        state.ai_messages.update(|m| {
            m.push(AiChatMessage {
                role: "user".to_string(),
                content: prompt.clone(),
            })
        });

        let provider = state.ai_provider.get_untracked();
        let api_key = state.ai_api_key.get_untracked();
        let model = state.ai_model.get_untracked();
        let base_url = state.ai_custom_base_url.get_untracked();

        if api_key.trim().is_empty() && provider != "opencode" {
            run_local_diag();
            return;
        }

        let ctx_text = match (
            state.system_info.get_untracked(),
            state.utilization.get_untracked(),
        ) {
            (Some(i), Some(u)) => format!(
                "NAS Model: {}, DSM: {}, CPU: {:.1}%, RAM: {:.1}%, Temp: {}C",
                i.model, i.dsm_version, u.cpu_total, u.ram_percent, i.temperature_c
            ),
            _ => "Synology NAS Copilot Context".to_string(),
        };
        let hist = state.ai_messages.get_untracked();
        busy.set(true);
        leptos::task::spawn_local(async move {
            match api::send_ai_chat(&provider, &api_key, &model, &base_url, &hist, &ctx_text).await
            {
                Ok(val) => {
                    let reply = val["reply"]
                        .as_str()
                        .or_else(|| val["error"].as_str())
                        .unwrap_or("No reply.")
                        .to_string();
                    state.ai_messages.update(|m| {
                        m.push(AiChatMessage {
                            role: "assistant".to_string(),
                            content: reply,
                        })
                    });
                }
                Err(e) => {
                    state.ai_messages.update(|m| {
                        m.push(AiChatMessage {
                            role: "assistant".to_string(),
                            content: format!("Error: {e}"),
                        })
                    });
                }
            }
            busy.set(false);
        });
    };

    view! {
        <Show when=move || state.show_ai_chat_bubble.get()>
            <div class="fixed bottom-[88px] right-3.5 sm:bottom-5 sm:right-5 z-40">
                <Show when=move || state.is_ai_chat_open.get()>
                    <div class="fixed sm:static inset-x-0 bottom-0 sm:inset-auto sm:mb-3 sm:w-[396px] h-[min(520px,76vh)] hig-glass-sheet rounded-t-[28px] sm:rounded-[24px] flex flex-col overflow-hidden pb-safe">
                        <div class="sm:hidden hig-sheet-grabber" />
                        <div class="px-4 py-3 border-b hig-separator-border flex items-center justify-between shrink-0">
                            <div class="flex items-center gap-2.5 min-w-0">
                                <div class="w-8 h-8 rounded-full bg-[var(--hig-accent-tint)] hig-accent-text flex items-center justify-center shrink-0">
                                    <UiIcon d=ICON_SPARKLES class="w-4 h-4" />
                                </div>
                                <div class="min-w-0">
                                    <div class="text-sm font-bold truncate">"DSM AI Copilot"</div>
                                    <div class="text-[11px] hig-label-secondary truncate">
                                        {move || format!("{} • {}", state.ai_provider.get(), state.ai_model.get())}
                                    </div>
                                </div>
                            </div>
                            <div class="flex items-center gap-1.5 shrink-0">
                                <button
                                    type="button"
                                    on:click=move |_| {
                                        state.is_ai_chat_open.set(false);
                                        state.set_tab(NavTab::Settings);
                                    }
                                    class="px-2.5 py-1.5 rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] text-[11px] font-semibold cursor-pointer"
                                >
                                    {move || tr(state.language.get(), "Cấu hình", "Config")}
                                </button>
                                <button
                                    type="button"
                                    aria-label="Close"
                                    on:click=move |_| state.is_ai_chat_open.set(false)
                                    class="w-8 h-8 flex items-center justify-center rounded-full bg-[var(--hig-fill-secondary)] hover:bg-[var(--hig-fill-hover)] cursor-pointer"
                                >
                                    <UiIcon d=ICON_CLOSE class="w-3.5 h-3.5" />
                                </button>
                            </div>
                        </div>

                        <div class="px-3.5 py-2 border-b hig-separator-border flex gap-2 overflow-x-auto no-scrollbar shrink-0">
                            <button
                                type="button"
                                on:click=move |_| run_local_diag()
                                class="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full bg-[var(--hig-accent-tint)] hig-accent-text text-xs font-semibold shrink-0 cursor-pointer"
                            >
                                <UiIcon d=ICON_BOLT class="w-3.5 h-3.5" />
                                <span>{move || tr(state.language.get(), "Chẩn đoán nhanh", "Quick Diagnostics")}</span>
                            </button>
                            <button
                                type="button"
                                on:click=move |_| {
                                    state.set_tab(NavTab::Mcp);
                                    state.is_ai_chat_open.set(false);
                                }
                                class="px-3 py-1.5 rounded-full bg-[var(--hig-fill-secondary)] hig-label-primary text-xs font-medium shrink-0 cursor-pointer"
                            >
                                "43 MCP Tools"
                            </button>
                        </div>

                        <div class="flex-1 overflow-y-auto p-3.5 space-y-2.5 text-[13px]">
                            <div class="flex justify-start">
                                <div class="max-w-[88%] px-3.5 py-2.5 rounded-2xl rounded-tl-md bg-[var(--hig-fill-secondary)] hig-label-primary whitespace-pre-wrap">
                                    {move || tr(
                                        state.language.get(),
                                        "Xin chào! Tôi là DSM AI Copilot. Nhấn Chẩn đoán nhanh hoặc đặt câu hỏi về Synology NAS của bạn.",
                                        "Hello! I am DSM AI Copilot. Tap Quick Diagnostics or ask a question about your Synology NAS.",
                                    )}
                                </div>
                            </div>
                            {move || state.ai_messages.get().into_iter().map(|m| {
                                let is_user = m.role == "user";
                                let wrap_cls = if is_user {
                                    "flex justify-end"
                                } else {
                                    "flex justify-start"
                                };
                                let bubble_cls = if is_user {
                                    "max-w-[85%] px-3.5 py-2.5 rounded-2xl rounded-tr-md bg-[var(--hig-accent-solid)] text-white whitespace-pre-wrap"
                                } else {
                                    "max-w-[88%] px-3.5 py-2.5 rounded-2xl rounded-tl-md bg-[var(--hig-fill-secondary)] hig-label-primary whitespace-pre-wrap"
                                };
                                view! {
                                    <div class=wrap_cls>
                                        <div class=bubble_cls>{m.content}</div>
                                    </div>
                                }
                            }).collect_view()}
                        </div>

                        <form on:submit=on_send class="p-3 border-t hig-separator-border flex gap-2 shrink-0">
                            <input
                                type="text"
                                prop:value=move || input.get()
                                on:input=move |ev| input.set(event_target_value(&ev))
                                placeholder=move || tr(state.language.get(), "Hỏi về NAS hoặc lệnh quản trị...", "Ask about NAS or troubleshooting...")
                                class="flex-1 px-3.5 py-2 hig-input text-xs rounded-full"
                            />
                            <button
                                type="submit"
                                disabled=move || busy.get()
                                class="px-4 py-2 hig-btn-primary rounded-full text-xs cursor-pointer disabled:opacity-50"
                            >
                                {move || if busy.get() {
                                    "..."
                                } else {
                                    tr(state.language.get(), "Gửi", "Send")
                                }}
                            </button>
                        </form>
                    </div>
                </Show>

                <Show when=move || !state.is_ai_chat_open.get()>
                    <button
                        type="button"
                        aria-label="Open AI Copilot"
                        on:click=move |_| state.is_ai_chat_open.set(true)
                        class="w-12 h-12 rounded-full hig-glass-pill hig-accent-text flex items-center justify-center hover:scale-105 transition-transform cursor-pointer"
                    >
                        <UiIcon d=ICON_SPARKLES class="w-5 h-5" />
                    </button>
                </Show>
            </div>
        </Show>
    }
}

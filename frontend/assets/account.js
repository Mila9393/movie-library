export const accountWords = {
  en: {
    account:"My account", accountAdmin:"Manage accounts", verifiedEmail:"Email confirmed", unverifiedEmail:"Email not confirmed",
    verifyEmail:"Confirm email", resendVerification:"Send a verification link", forgotPassword:"Forgot your password?",
    recoveryTitle:"Reset your password", sendLink:"Send link", confirmEmailAction:"Confirm my email",
    currentPassword:"Current password", newPassword:"New password", changePassword:"Change password",
    resetPassword:"Save new password", deleteAccount:"Delete account", deleteAccountWarning:"This permanently removes the account and its personal collection, ratings and notes.",
    invitationRequired:"Registration is by invitation.", invited:"Use the email address that received this invitation.",
    emailRequested:"If the address is eligible, a link will be sent.", verifyBeforeLogin:"Check your email to confirm your account, then sign in.",
    verifiedStatus:"Email confirmed. You can sign in.", passwordUpdated:"Password saved. Sign in with the new password.",
    accountDeleted:"The account and its personal collection were deleted.", invalidAccountLink:"This link is invalid or has expired.",
    wrongCurrentPassword:"The current password is incorrect.", ownerDeletion:"Choose another site owner before deleting this account.",
    accountUnavailable:"Account email is temporarily unavailable.", invitationSent:"Invitation requested. Check delivery before sharing access.",
    inviteAccount:"Send invitation", accountEnabled:"Active", accountDisabled:"Disabled", enableAccount:"Enable",
    disableAccount:"Disable", previousAccounts:"Previous", nextAccounts:"Next", updateAccount:"Account updated.",
    mailCooldown:"Wait a minute before sending another invitation."
  },
  fr: {
    account:"Mon compte", accountAdmin:"Gérer les comptes", verifiedEmail:"Adresse confirmée", unverifiedEmail:"Adresse non confirmée",
    verifyEmail:"Confirmer l’adresse", resendVerification:"Envoyer un lien de confirmation", forgotPassword:"Mot de passe oublié ?",
    recoveryTitle:"Réinitialiser le mot de passe", sendLink:"Envoyer le lien", confirmEmailAction:"Confirmer mon adresse",
    currentPassword:"Mot de passe actuel", newPassword:"Nouveau mot de passe", changePassword:"Changer le mot de passe",
    resetPassword:"Enregistrer le nouveau mot de passe", deleteAccount:"Supprimer le compte", deleteAccountWarning:"Le compte, la collection personnelle, les notes et les évaluations seront définitivement supprimés.",
    invitationRequired:"L’inscription se fait sur invitation.", invited:"Utilisez l’adresse e-mail qui a reçu cette invitation.",
    emailRequested:"Si l’adresse est admissible, un lien lui sera envoyé.", verifyBeforeLogin:"Confirmez votre adresse depuis le message reçu, puis connectez-vous.",
    verifiedStatus:"Adresse confirmée. Vous pouvez vous connecter.", passwordUpdated:"Mot de passe enregistré. Reconnectez-vous avec le nouveau.",
    accountDeleted:"Le compte et sa collection personnelle ont été supprimés.", invalidAccountLink:"Ce lien est invalide ou a expiré.",
    wrongCurrentPassword:"Le mot de passe actuel est incorrect.", ownerDeletion:"Choisissez un autre propriétaire avant de supprimer ce compte.",
    accountUnavailable:"L’envoi de messages est temporairement indisponible.", invitationSent:"Envoi demandé. Vérifiez la réception du message.",
    inviteAccount:"Envoyer une invitation", accountEnabled:"Actif", accountDisabled:"Désactivé", enableAccount:"Activer",
    disableAccount:"Désactiver", previousAccounts:"Précédent", nextAccounts:"Suivant", updateAccount:"Compte mis à jour.",
    mailCooldown:"Attendez une minute avant de renvoyer une invitation."
  },
  ru: {
    account:"Мой аккаунт", accountAdmin:"Управление аккаунтами", verifiedEmail:"Почта подтверждена", unverifiedEmail:"Почта не подтверждена",
    verifyEmail:"Подтвердить почту", resendVerification:"Отправить ссылку для подтверждения", forgotPassword:"Забыли пароль?",
    recoveryTitle:"Восстановление пароля", sendLink:"Отправить ссылку", confirmEmailAction:"Подтвердить мою почту",
    currentPassword:"Текущий пароль", newPassword:"Новый пароль", changePassword:"Сменить пароль",
    resetPassword:"Сохранить новый пароль", deleteAccount:"Удалить аккаунт", deleteAccountWarning:"Аккаунт, личная коллекция, оценки и заметки будут удалены без возможности отмены.",
    invitationRequired:"Регистрация доступна по приглашению.", invited:"Укажи адрес почты, на который пришло приглашение.",
    emailRequested:"Если для этого адреса доступно действие, письмо со ссылкой будет отправлено.", verifyBeforeLogin:"Открой письмо, подтверди адрес и затем войди.",
    verifiedStatus:"Почта подтверждена. Теперь можно войти.", passwordUpdated:"Пароль сохранён. Войди с новым паролем.",
    accountDeleted:"Аккаунт и его личная коллекция удалены.", invalidAccountLink:"Ссылка недействительна или срок её действия истёк.",
    wrongCurrentPassword:"Текущий пароль введён неверно.", ownerDeletion:"Перед удалением этого аккаунта назначь другого владельца сайта.",
    accountUnavailable:"Отправка писем временно недоступна.", invitationSent:"Приглашение поставлено в очередь. Проверь, что письмо пришло.",
    inviteAccount:"Отправить приглашение", accountEnabled:"Активен", accountDisabled:"Отключён", enableAccount:"Включить",
    disableAccount:"Отключить", previousAccounts:"Назад", nextAccounts:"Дальше", updateAccount:"Аккаунт обновлён.",
    mailCooldown:"Подожди минуту перед повторным приглашением."
  }
};

export function takeAccountLink() {
  const values = new URLSearchParams(location.hash.slice(1));
  const action = values.get("account");
  if (!["invite", "verify", "reset"].includes(action)) return null;
  history.replaceState(null, "", location.pathname + location.search);
  const token = values.get("token");
  return { action, token: /^[A-Za-z0-9_-]{43}$/.test(token || "") ? token : null };
}

export function initAccountUi({ api, t, profile, options, signOut, authEmail }) {
  const $ = id => document.getElementById(id);
  const profileDialog = $("account-dialog");
  const emailDialog = $("account-email-dialog");
  const adminDialog = $("account-admin-dialog");
  const requestForm = $("account-email-request");
  const resetForm = $("account-reset");
  const confirmForm = $("account-verify");
  const adminList = $("admin-list");
  const adminStatus = $("admin-status");
  const adminDelete = $("admin-delete");
  let emailAction;
  let emailToken;
  let page = 0;
  let rows = [];
  let hasNext = false;
  let adminRequest;
  let selectedAccount;

  function errorText(error, context) {
    if (error.status === 401) return t("sessionEnded");
    if (error.status === 403 && (context === "password" || context === "verification")) return t("wrongCurrentPassword");
    if (error.status === 409 && context === "password") return t("ownerDeletion");
    if (error.status === 409 && context === "invite") return t("duplicateEmail");
    if (error.status === 400 && (context === "link" || context === "verification")) return t("invalidAccountLink");
    if (error.status === 400) return t("invalidFields");
    if (error.status === 429) return t("mailCooldown");
    if (error.status === 503) return t("accountUnavailable");
    return t("failed");
  }

  function run(form, status, action, context) {
    form.addEventListener("submit", async event => {
      event.preventDefault();
      const submit = form.querySelector('button[type="submit"]');
      const data = Object.fromEntries(new FormData(form));
      if (data.newPassword && new TextEncoder().encode(data.newPassword).length > 72) {
        status.textContent = t("shortPassword");
        return;
      }
      submit.disabled = true;
      status.textContent = "";
      try {
        await action(data);
        form.reset();
      } catch (error) {
        if (error.status === 401 && profile()) signOut(t("sessionEnded"));
        else status.textContent = errorText(error, context);
      } finally {
        submit.disabled = false;
      }
    });
  }

  function showEmail(action, token = null) {
    emailAction = action;
    emailToken = token;
    requestForm.hidden = action !== "requestReset" && action !== "requestVerify";
    confirmForm.hidden = action !== "verify";
    resetForm.hidden = action !== "reset";
    requestForm.elements.email.value = profile()?.email || authEmail();
    $("account-email-status").textContent = "";
    render();
    if (!emailDialog.open) emailDialog.showModal();
  }

  function openLink(link) {
    if (!link || link.action === "invite") return;
    if (!link.token) {
      $("auth-status").textContent = t("invalidAccountLink");
      return;
    }
    showEmail(link.action, link.token);
  }

  function buildAccountRow(account) {
    const row = document.createElement("li");
    const text = document.createElement("span");
    text.textContent = account.name + " · " + account.email + " · "
      + t(account.enabled ? "accountEnabled" : "accountDisabled") + " · "
      + t(account.emailVerified ? "verifiedEmail" : "unverifiedEmail");
    row.append(text);
    if (account.owner) return row;

    const toggle = document.createElement("button");
    toggle.type = "button";
    toggle.textContent = t(account.enabled ? "disableAccount" : "enableAccount");
    toggle.addEventListener("click", async () => {
      toggle.disabled = true;
      try {
        await api("/api/admin/accounts/" + account.id, { method:"PATCH", data:{ enabled:!account.enabled } });
        await loadAccounts(page);
        adminStatus.textContent = t("updateAccount");
      } catch (error) {
        if (error.status === 401) signOut(t("sessionEnded"));
        else adminStatus.textContent = errorText(error);
      } finally {
        toggle.disabled = false;
      }
    });
    const remove = document.createElement("button");
    remove.type = "button";
    remove.textContent = t("deleteAccount");
    remove.addEventListener("click", () => {
      selectedAccount = account;
      $("admin-delete-target").textContent = account.email;
      adminDelete.reset();
      adminDelete.hidden = false;
      adminDelete.elements.currentPassword.focus();
    });
    row.append(toggle, remove);
    return row;
  }

  async function loadAccounts(targetPage) {
    adminRequest?.abort();
    const request = new AbortController();
    adminRequest = request;
    adminStatus.textContent = t("loading");
    try {
      const result = await api("/api/admin/accounts?page=" + targetPage, { signal:request.signal });
      if (request.signal.aborted) return;
      page = targetPage;
      rows = result.accounts;
      hasNext = result.hasNext;
      adminStatus.textContent = "";
      render();
    } catch (error) {
      if (request.signal.aborted) return;
      if (error.status === 401) signOut(t("sessionEnded"));
      else adminStatus.textContent = errorText(error);
    }
  }

  function render() {
    const account = profile();
    $("account-email").textContent = account?.email || "";
    $("account-verification").textContent = account ? t(account.emailVerified ? "verifiedEmail" : "unverifiedEmail") : "";
    $("profile-verify").hidden = !account || account.emailVerified || !options().mailEnabled;
    $("open-admin").hidden = !account?.owner;
    $("account-delete-section").hidden = Boolean(account?.owner);
    $("admin-invite").hidden = !options().mailEnabled;
    $("account-email-title").textContent = t(
      emailAction === "reset" || emailAction === "requestReset" ? "recoveryTitle" : "verifyEmail");
    if (adminDialog.open) {
      adminList.replaceChildren(...rows.map(buildAccountRow));
      $("admin-prev").disabled = page === 0;
      $("admin-next").disabled = !hasNext;
    }
  }

  function reset() {
    profileDialog.close();
    adminDialog.close();
    emailDialog.close();
    adminRequest?.abort();
    rows = [];
    selectedAccount = null;
    adminList.replaceChildren();
    adminDelete.hidden = true;
    for (const form of [requestForm, resetForm, confirmForm, $("account-change"), $("account-delete"), adminDelete]) {
      form.reset();
    }
  }

  $("open-account").addEventListener("click", () => {
    $("account-status").textContent = "";
    render();
    profileDialog.showModal();
  });
  $("profile-verify").addEventListener("click", () => {
    profileDialog.close();
    showEmail("requestVerify");
  });
  $("forgot-password").addEventListener("click", () => showEmail("requestReset"));
  $("resend-verification").addEventListener("click", () => showEmail("requestVerify"));
  $("open-admin").addEventListener("click", () => {
    profileDialog.close();
    adminDelete.hidden = true;
    rows = [];
    adminDialog.showModal();
    render();
    void loadAccounts(0);
  });
  $("admin-prev").addEventListener("click", () => { if (page > 0) void loadAccounts(page - 1); });
  $("admin-next").addEventListener("click", () => { if (hasNext) void loadAccounts(page + 1); });
  adminDialog.addEventListener("close", () => adminRequest?.abort());
  emailDialog.addEventListener("close", () => {
    emailToken = null;
    requestForm.reset();
    resetForm.reset();
  });

  run(requestForm, $("account-email-status"), async ({ email }) => {
    const route = emailAction === "requestReset" ? "/auth/password/request" : "/auth/verification/request";
    await api(route, { method:"POST", data:{ email:email.trim() } });
    $("account-email-status").textContent = t("emailRequested");
  });
  run(confirmForm, $("account-email-status"), async ({ currentPassword }) => {
    await api("/auth/verification/confirm", { method:"POST", data:{ token:emailToken, currentPassword } });
    signOut(t("verifiedStatus"));
  }, "verification");
  run(resetForm, $("account-email-status"), async ({ newPassword }) => {
    await api("/auth/password/reset", { method:"POST", data:{ token:emailToken, newPassword } });
    signOut(t("passwordUpdated"));
  }, "link");
  run($("account-change"), $("account-status"), async data => {
    await api("/api/user/password", { method:"PUT", data });
    signOut(t("passwordUpdated"));
  }, "password");
  run($("account-delete"), $("account-status"), async data => {
    await api("/api/user/profile", { method:"DELETE", data });
    signOut(t("accountDeleted"));
  }, "password");
  run($("admin-invite"), adminStatus, async ({ email }) => {
    await api("/api/admin/accounts/invitations", { method:"POST", data:{ email:email.trim() } });
    adminStatus.textContent = t("invitationSent");
  }, "invite");
  run(adminDelete, adminStatus, async data => {
    if (!selectedAccount) return;
    await api("/api/admin/accounts/" + selectedAccount.id, { method:"DELETE", data });
    adminDelete.hidden = true;
    selectedAccount = null;
    await loadAccounts(page > 0 && rows.length === 1 ? page - 1 : page);
    adminStatus.textContent = t("accountDeleted");
  }, "password");

  return { openLink, render, reset };
}

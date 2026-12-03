<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<style>
.auth-provider-selection {
  max-width: 37.5em;
  margin: 2.5em auto;
  padding: 0 1em;
}

.auth-provider-option {
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  padding: 1.875em;
  margin-bottom: 1.25em;
  text-align: center;
  transition: all 0.3s ease;
  background-color: #f9f9f9;
}

.auth-provider-option:hover {
  border-color: #d32f2f;
  background-color: #fff;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.auth-provider-button {
  display: inline-block;
  padding: 0.9375em 2.5em;
  font-size: 1.125em;
  font-weight: bold;
  color: #fff !important;
  background-color: #d32f2f !important;
  background-image: none !important;
  border: none;
  border-radius: 4px;
  text-decoration: none;
  transition: background-color 0.3s ease;
  margin: 0.625em 0;
}

.auth-provider-button:hover {
  background-color: #b71c1c !important;
  background-image: none !important;
  text-decoration: none;
  color: #fff !important;
}

.auth-provider-description {
  margin: 1em 0;
  color: #666;
  font-size: 1em;
  text-align: center;
  padding: 0;
  width: 100%;
}

.auth-provider-title {
  font-size: 1em;
  font-weight: bold;
  margin: 0 0 0.625em 0;
  color: #333;
  text-align: center;
}
</style>

<div class="auth-provider-selection">
  <p style="text-align: center; font-size: 1em; margin-bottom: 1.875em;">
    <a:message key="auth.provider.selection.description"/>
  </p>

  <div class="auth-provider-option">
    <div class="auth-provider-title">
      <a:message key="auth.provider.entraid.button"/>
    </div>
    <p class="auth-provider-description">
      <a:message key="auth.provider.entraid.description"/>
    </p>
    <a href="${pageContext.request.contextPath}/auth/entraid/initiate<c:if test='${not empty originalUrl and originalUrl ne "null"}'>?originalUrl=${originalUrl}</c:if>" class="auth-provider-button">
      <a:message key="common.login.button"/>
    </a>
  </div>

  <div class="auth-provider-option">
    <div class="auth-provider-title">
      <a:message key="auth.provider.eduid.button"/>
    </div>
    <p class="auth-provider-description">
      <a:message key="auth.provider.eduid.description"/>
    </p>
    <a href="${pageContext.request.contextPath}/auth/eduid/initiate<c:if test='${not empty originalUrl and originalUrl ne "null"}'>?originalUrl=${originalUrl}</c:if>" class="auth-provider-button">
      <a:message key="common.login.button"/>
    </a>
  </div>
</div>


package org.delcom.ifs25059springbootcompetia.framework.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Session boundary for authenticated COMPETIA users. */
public final class AuthSession {
    public static final String ACCOUNT_ID_KEY = "COMPETIA_ACCOUNT_ID";
    public static final String LOGGED_OUT_KEY = "COMPETIA_LOGGED_OUT";

    private AuthSession() { }

    public static void authenticate(HttpServletRequest request, Long accountId) {
        HttpSession current = request.getSession(false);
        if (current != null) {
            try { request.changeSessionId(); } catch (IllegalStateException ignored) { }
        }
        HttpSession session = request.getSession(true);
        session.removeAttribute(LOGGED_OUT_KEY);
        session.setAttribute(ACCOUNT_ID_KEY, accountId);
    }

    public static Long accountId(HttpSession session) {
        Object value = session == null ? null : session.getAttribute(ACCOUNT_ID_KEY);
        return value instanceof Long id ? id : null;
    }

    public static boolean isLoggedOut(HttpSession session) {
        return session != null && Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY));
    }

    public static void logout(HttpServletRequest request) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        request.getSession(true).setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
    }
}

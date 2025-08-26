import React from "react";

export default function AuthForm() {
  // VIEW STATES
  const [isLogin, setIsLogin] = React.useState(true);
  const [showReset, setShowReset] = React.useState(false);

  // LOGIN
  const [loginEmail, setLoginEmail] = React.useState("");
  const [loginPassword, setLoginPassword] = React.useState("");
  const [rememberMe, setRememberMe] = React.useState(false);
  const [role, setRole] = React.useState("member"); // member, admin, librarian

  // REGISTER
  const [regName, setRegName] = React.useState("");
  const [regMemberId, setRegMemberId] = React.useState("");
  const [regEmail, setRegEmail] = React.useState("");
  const [regPassword, setRegPassword] = React.useState("");

  // RESET PASSWORD
  const [resetEmail, setResetEmail] = React.useState("");
  const [otpSent, setOtpSent] = React.useState(false);
  const [otp, setOtp] = React.useState("");
  const [newPassword, setNewPassword] = React.useState("");

  // UX
  const [loading, setLoading] = React.useState(false);
  const [error, setError] = React.useState("");
  const [success, setSuccess] = React.useState("");

  const API_BASE = "http://localhost:8080/api/auth";

  const clearMessages = () => {
    setError("");
    setSuccess("");
  };

  const resetResetStates = () => {
    setOtpSent(false);
    setOtp("");
    setNewPassword("");
    setResetEmail("");
  };

  const switchToLogin = () => {
    setIsLogin(true);
    setShowReset(false);
    resetResetStates();
    clearMessages();
  };

  const switchToRegister = () => {
    setIsLogin(false);
    setShowReset(false);
    resetResetStates();
    clearMessages();
  };

  // ===== LOGIN HANDLER =====
  const handleLogin = async (e) => {
    e.preventDefault();
    clearMessages();
    setLoading(true);
    try {
      const res = await fetch(`${API_BASE}/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          email: loginEmail.trim(),
          password: loginPassword,
          role,
        }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Login failed");

      // Store token
      if (data.sessionToken) {
        if (rememberMe) localStorage.setItem("token", data.sessionToken);
        else sessionStorage.setItem("token", data.sessionToken);
      }

      setSuccess(data.message || "Login successful");

      // Redirect based on role
      if (data.role === "admin") window.location.href = "/admin-dashboard";
      else if (data.role === "librarian") window.location.href = "/librarian-dashboard";
      else window.location.href = "/member-dashboard";

    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // ===== REGISTER HANDLER =====
  const handleRegister = async (e) => {
    e.preventDefault();
    clearMessages();
    setLoading(true);
    try {
      let payload = { email: regEmail.trim(), password: regPassword, role };

      if (role === "member") {
        if (!regName.trim() || !regMemberId.trim()) throw new Error("Name and Member ID are required");
  payload.username = regName.trim();   // ✅ FIXED
  payload.memberId = regMemberId.trim();
} else if (role === "admin") {
  if (!regName.trim()) throw new Error("Name is required");
  payload.username = regName.trim();   // ✅ FIXED
}
      // librarian only email and password

      const res = await fetch(`${API_BASE}/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Registration failed");

      setSuccess(data.message || "Registration successful");
      setRegName("");
      setRegMemberId("");
      setRegEmail("");
      setRegPassword("");
      setIsLogin(true);

    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // ===== SEND OTP =====
  const handleSendOtp = async (e) => {
    e.preventDefault();
    clearMessages();
    setLoading(true);
    try {
      const res = await fetch(`${API_BASE}/password/otp`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email: resetEmail.trim() }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Failed to send OTP");

      setOtpSent(true);
      setSuccess(data.message || "OTP sent to your email");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  // ===== RESET PASSWORD =====
  const handleResetPassword = async (e) => {
    e.preventDefault();
    clearMessages();
    setLoading(true);
    try {
      const res = await fetch(`${API_BASE}/password/reset`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          email: resetEmail.trim(),
          otp: otp.trim(),
          newPassword,
        }),
      });

      const data = await res.json();
      if (!res.ok) throw new Error(data.message || "Reset failed");

      setSuccess(data.message || "Password reset successful");
      setShowReset(false);
      resetResetStates();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container">
      <div className="form-container">
        {/* Toggle */}
        <div className="form-toggle">
          <button className={isLogin ? "active" : ""} onClick={switchToLogin}>Login</button>
          <button className={!isLogin ? "active" : ""} onClick={switchToRegister}>Register</button>
        </div>

        {/* Forgot Password */}
        {showReset ? (
          <div className="form">
            <h2>Reset Password</h2>
            {!otpSent ? (
              <form onSubmit={handleSendOtp}>
                <input
                  type="email"
                  placeholder="Enter your registered email"
                  value={resetEmail}
                  onChange={(e) => setResetEmail(e.target.value)}
                  required
                />
                <button type="submit" disabled={loading}>{loading ? "Sending..." : "Send OTP"}</button>
              </form>
            ) : (
              <form onSubmit={handleResetPassword}>
                <input
                  type="text"
                  placeholder="Enter OTP"
                  value={otp}
                  onChange={(e) => setOtp(e.target.value)}
                  required
                />
                <input
                  type="password"
                  placeholder="Enter new password"
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  required
                />
                <button type="submit" disabled={loading}>{loading ? "Resetting..." : "Reset Password"}</button>
              </form>
            )}
            {error && <p style={{ color: "crimson" }}>{error}</p>}
            {success && <p style={{ color: "green" }}>{success}</p>}
            <p>
              <a href="#" onClick={() => { setShowReset(false); resetResetStates(); }}>Back to Login</a>
            </p>
          </div>
        ) : isLogin ? (
          // LOGIN FORM
          <div className="form">
            <h2>Login</h2>
            <select value={role} onChange={(e) => setRole(e.target.value)}>
              <option value="member">Member</option>
              <option value="admin">Admin</option>
              <option value="librarian">Librarian</option>
            </select>
            <input type="email" placeholder="Email" value={loginEmail} onChange={(e) => setLoginEmail(e.target.value)} />
            <input type="password" placeholder="Password" value={loginPassword} onChange={(e) => setLoginPassword(e.target.value)} />
            <label>
              <input type="checkbox" checked={rememberMe} onChange={() => setRememberMe(!rememberMe)} />
              Remember Me
            </label>
            <a href="#" onClick={() => { setShowReset(true); resetResetStates(); }}>Forgot Password?</a>
            <button onClick={handleLogin} disabled={loading}>{loading ? "Logging in..." : "Login"}</button>
            {error && <p style={{ color: "crimson" }}>{error}</p>}
            {success && <p style={{ color: "green" }}>{success}</p>}
            <p>Don't have an account? <a href="#" onClick={switchToRegister}>Register now</a></p>
          </div>
        ) : (
          // REGISTER FORM
          <div className="form">
            <h2>Register</h2>
            <select value={role} onChange={(e) => setRole(e.target.value)}>
              <option value="member">Member</option>
              <option value="admin">Admin</option>
              <option value="librarian">Librarian</option>
            </select>

            {role === "member" && (
              <>
                <input type="text" placeholder="Name" value={regName} onChange={(e) => setRegName(e.target.value)} />
                <input type="text" placeholder="Member ID" value={regMemberId} onChange={(e) => setRegMemberId(e.target.value)} />
                <input type="email" placeholder="Email" value={regEmail} onChange={(e) => setRegEmail(e.target.value)} />
                <input type="password" placeholder="Password" value={regPassword} onChange={(e) => setRegPassword(e.target.value)} />
              </>
            )}

            {role === "admin" && (
              <>
                <input type="text" placeholder="Name" value={regName} onChange={(e) => setRegName(e.target.value)} />
                <input type="email" placeholder="Email" value={regEmail} onChange={(e) => setRegEmail(e.target.value)} />
                <input type="password" placeholder="Password" value={regPassword} onChange={(e) => setRegPassword(e.target.value)} />
              </>
            )}

            {role === "librarian" && (
              <>
                <input type="email" placeholder="Email" value={regEmail} onChange={(e) => setRegEmail(e.target.value)} />
                <input type="password" placeholder="Password" value={regPassword} onChange={(e) => setRegPassword(e.target.value)} />
              </>
            )}

            <button onClick={handleRegister} disabled={loading}>{loading ? "Registering..." : "Register"}</button>
            {error && <p style={{ color: "crimson" }}>{error}</p>}
            {success && <p style={{ color: "green" }}>{success}</p>}
            <p>Already have an account? <a href="#" onClick={switchToLogin}>Login</a></p>
          </div>
        )}
      </div>
    </div>
  );
}
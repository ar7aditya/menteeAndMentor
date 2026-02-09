import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import {
  Box,
  Paper,
  TextField,
  Typography,
  Container,
  Alert,
  Collapse,
  useTheme,
} from "@mui/material";
import { Button } from "../components/Button";
import { ThemeToggle } from "../components/ThemeToggle";
import { useAuth } from "../context/AuthContext";

export const LoginPage: React.FC = () => {
  const navigate = useNavigate();
  const { login, isLoading, error, clearError, isAuthenticated } = useAuth();
  const theme = useTheme();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  // Redirect if already authenticated
  useEffect(() => {
    if (isAuthenticated) {
      navigate("/dashboard");
    }
  }, [isAuthenticated, navigate]);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await login(email, password);
      navigate("/dashboard");
    } catch {
      // Error is handled by AuthContext
    }
  };

  const handleQuickLogin = async (quickEmail: string) => {
    setEmail(quickEmail);
    setPassword("admin123");
    try {
      await login(quickEmail, "admin123");
      navigate("/dashboard");
    } catch {
      // Error is handled by AuthContext
    }
  };

  return (
    <Box
      sx={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        backgroundColor: theme.palette.background.default,
        backgroundImage:
          theme.palette.mode === "dark"
            ? "radial-gradient(circle at 20% 50%, rgba(250, 204, 21, 0.1) 0%, transparent 50%)"
            : "radial-gradient(circle at 80% 20%, rgba(245, 158, 11, 0.05) 0%, transparent 50%)",
        position: "relative",
      }}
    >
      {/* Theme Toggle - Top Right */}
      <Box
        sx={{
          position: "absolute",
          top: 20,
          right: 20,
          zIndex: 10,
        }}
      >
        <ThemeToggle />
      </Box>

      <Container maxWidth="sm">
        <Paper
          elevation={0}
          sx={{
            p: 4,
            backgroundColor: theme.palette.background.paper,
            border: `1px solid ${theme.palette.divider}`,
            borderRadius: 3,
            boxShadow:
              theme.palette.mode === "dark"
                ? "0 4px 6px rgba(0, 0, 0, 0.4)"
                : "0 1px 3px rgba(0, 0, 0, 0.1)",
          }}
        >
          {/* Logo */}
          <Box sx={{ textAlign: "center", mb: 4 }}>
            <Typography
              variant="h4"
              sx={{
                fontWeight: 700,
                color: theme.palette.primary.main,
                mb: 1,
              }}
            >
              Mentorship Portal
            </Typography>
            <Typography
              variant="body2"
              sx={{ color: theme.palette.text.secondary }}
            >
              Sign in to continue
            </Typography>
          </Box>

          {/* Error Alert */}
          <Collapse in={!!error}>
            <Alert 
              severity="error" 
              onClose={clearError}
              sx={{ mb: 3 }}
            >
              {error}
            </Alert>
          </Collapse>

          {/* Login Form */}
          <form onSubmit={handleLogin}>
            <TextField
              fullWidth
              label="Email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
              sx={{ mb: 2 }}
              InputLabelProps={{
                sx: { color: theme.palette.text.secondary }
              }}
            />
            <TextField
              fullWidth
              label="Password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
              sx={{ mb: 3 }}
              InputLabelProps={{
                sx: { color: theme.palette.text.secondary }
              }}
            />
            <Button
              type="submit"
              fullWidth
              variant="contained"
              isLoading={isLoading}
              sx={{ mb: 3 }}
            >
              Sign In
            </Button>
          </form>

          {/* Quick Login Options */}
          <Box
            sx={{
              p: 2,
              backgroundColor:
                theme.palette.mode === "dark"
                  ? "rgba(250, 204, 21, 0.05)"
                  : "rgba(245, 158, 11, 0.05)",
              border: `1px solid ${
                theme.palette.mode === "dark"
                  ? "rgba(250, 204, 21, 0.2)"
                  : "rgba(245, 158, 11, 0.2)"
              }`,
              borderRadius: 1,
              mb: 3,
            }}
          >
            <Typography
              variant="caption"
              sx={{ color: theme.palette.primary.main, fontWeight: 600 }}
            >
              Quick Login (Demo Accounts)
            </Typography>
            <Typography
              variant="caption"
              sx={{
                display: "block",
                color: theme.palette.text.secondary,
                mt: 0.5,
                mb: 2,
              }}
            >
              Password for all accounts: admin123
            </Typography>
            <Box sx={{ display: "flex", flexWrap: "wrap", gap: 1 }}>
              <Button
                size="small"
                variant="outlined"
                onClick={() => handleQuickLogin("admin@company.com")}
                disabled={isLoading}
              >
                Admin
              </Button>
              <Button
                size="small"
                variant="outlined"
                onClick={() => handleQuickLogin("sarah@company.com")}
                disabled={isLoading}
              >
                Mentor (Sarah)
              </Button>
              <Button
                size="small"
                variant="outlined"
                onClick={() => handleQuickLogin("emma@company.com")}
                disabled={isLoading}
              >
                Mentee (Emma)
              </Button>
            </Box>
          </Box>

          {/* Registration Link */}
          <Box sx={{ textAlign: "center" }}>
            <Typography
              variant="body2"
              sx={{ color: theme.palette.text.secondary }}
            >
              Don't have an account?{" "}
              <Typography
                component="span"
                sx={{
                  color: theme.palette.primary.main,
                  cursor: "pointer",
                  fontWeight: 600,
                  "&:hover": { textDecoration: "underline" },
                }}
                onClick={() => navigate("/register")}
              >
                Register here
              </Typography>
            </Typography>
          </Box>
        </Paper>
      </Container>
    </Box>
  );
};

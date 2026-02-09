import React, { useState, useEffect } from "react";
import {
  Box,
  Typography,
  useTheme,
  Card as MUICard,
  CardContent,
  Avatar,
  useMediaQuery,
  CircularProgress,
} from "@mui/material";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { Users, BookMarked } from "lucide-react";
import { programService, userService } from "../api";
import { Mentee, MentorMapping } from "../types";

export const MentorDashboard: React.FC = () => {
  const theme = useTheme();
  const navigate = useNavigate();
  const { currentUser } = useAuth();
  const isMobile = useMediaQuery(theme.breakpoints.down("md"));

  const [assignedMentees, setAssignedMentees] = useState<Mentee[]>([]);
  const [loading, setLoading] = useState(true);

  // Fetch assigned mentees from API
  useEffect(() => {
    const fetchAssignedMentees = async () => {
      if (!currentUser?.id) return;
      
      try {
        setLoading(true);
        // Get mappings for this mentor
        const mappings = await programService.getMappingsByMentor(currentUser.id);
        
        // Get mentee details for each mapping
        const menteePromises = mappings.map(m => 
          userService.getMenteeByUserId(m.menteeId).catch(() => null)
        );
        const mentees = (await Promise.all(menteePromises)).filter(Boolean) as Mentee[];
        setAssignedMentees(mentees);
      } catch (err) {
        console.error('Failed to fetch assigned mentees:', err);
        setAssignedMentees([]);
      } finally {
        setLoading(false);
      }
    };

    fetchAssignedMentees();
  }, [currentUser?.id]);

  const getInitials = (name: string) =>
    name
      .split(" ")
      .map((n) => n[0])
      .join("")
      .toUpperCase();

  // Navigation card component
  const NavCard: React.FC<{
    title: string;
    description: string;
    icon: React.ReactNode;
    onClick: () => void;
    color: "primary" | "success";
    metadata?: string;
  }> = ({ title, description, icon, onClick, color, metadata }) => {
    const colorMap = {
      primary: theme.palette.primary,
      success: theme.palette.success,
    };
    const selectedColor = colorMap[color];

    return (
      <MUICard
        onClick={onClick}
        sx={{
          cursor: "pointer",
          height: "100%",
          display: "flex",
          flexDirection: "column",
          transition: "all 0.3s cubic-bezier(0.4, 0, 0.2, 1)",
          background: theme.palette.mode === "dark" 
            ? `linear-gradient(135deg, ${theme.palette.background.paper} 0%, rgba(${color === 'primary' ? '33, 150, 243' : '76, 175, 80'}, 0.05) 100%)`
            : `linear-gradient(135deg, ${theme.palette.background.paper} 0%, rgba(${color === 'primary' ? '33, 150, 243' : '76, 175, 80'}, 0.08) 100%)`,
          border: `2px solid ${selectedColor.main}`,
          "&:hover": {
            transform: "translateY(-8px)",
            boxShadow: `0 20px 40px ${theme.palette.mode === 'dark' ? 'rgba(0,0,0,0.5)' : 'rgba(0,0,0,0.15)'}`,
            borderColor: selectedColor.dark,
          },
        }}
      >
        <CardContent
          sx={{
            display: "flex",
            flexDirection: "column",
            alignItems: "center",
            textAlign: "center",
            flex: 1,
            gap: 2,
            pt: 4,
            pb: 4,
          }}
        >
          <Box
            sx={{
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              width: 80,
              height: 80,
              borderRadius: "50%",
              backgroundColor: selectedColor.main,
              color: selectedColor.contrastText,
            }}
          >
            {icon}
          </Box>

          <Box>
            <Typography
              variant="h5"
              fontWeight={700}
              color="text.primary"
              sx={{ mb: 1 }}
            >
              {title}
            </Typography>
            <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
              {description}
            </Typography>
            {metadata && (
              <Typography variant="caption" color="text.secondary">
                {metadata}
              </Typography>
            )}
          </Box>
        </CardContent>
      </MUICard>
    );
  };

  return (
    <Box
      sx={{
        minHeight: "100vh",
        background: theme.palette.mode === "dark"
          ? `linear-gradient(135deg, ${theme.palette.background.default} 0%, rgba(33, 150, 243, 0.05) 100%)`
          : `linear-gradient(135deg, ${theme.palette.background.default} 0%, rgba(33, 150, 243, 0.03) 100%)`,
      }}
    >
      {/* Welcome Section */}
      <Box sx={{ mb: 6, textAlign: "center" }}>
        <Typography
          variant="h3"
          fontWeight={800}
          color="text.primary"
          sx={{ mb: 1.5 }}
        >
          Welcome, <span style={{ color: theme.palette.primary.main }}>{currentUser?.name}</span>
        </Typography>
        <Typography
          variant="h6"
          color="text.secondary"
          fontWeight={400}
          sx={{ mb: 4 }}
        >
          Manage and mentor your mentees effectively
        </Typography>

        {/* Mentees Summary */}
        <Box
          sx={{
            display: "inline-flex",
            alignItems: "center",
            gap: 3,
            px: 4,
            py: 2.5,
            borderRadius: 3,
            backgroundColor: theme.palette.action.hover,
            border: `1px solid ${theme.palette.divider}`,
            mb: 2,
          }}
        >
          <Box>
            <Typography variant="caption" color="text.secondary">
              Mentees Assigned
            </Typography>
            <Typography
              variant="h5"
              fontWeight={700}
              color="primary.main"
              sx={{ mt: 0.5 }}
            >
              {assignedMentees.length}
            </Typography>
          </Box>

          {assignedMentees.length > 0 && (
            <Box
              sx={{
                pl: 2,
                borderLeft: `1px solid ${theme.palette.divider}`,
              }}
            >
              <Typography variant="caption" color="text.secondary">
                Your Team
              </Typography>
              <Box sx={{ display: "flex", gap: 0.5, mt: 0.5 }}>
                {assignedMentees.slice(0, 3).map((mentee) => (
                  <Avatar
                    key={mentee?.id}
                    sx={{
                      width: 32,
                      height: 32,
                      bgcolor: theme.palette.primary.main,
                      fontWeight: 700,
                      fontSize: "0.75rem",
                    }}
                    title={mentee?.name}
                  >
                    {getInitials(mentee?.name || "")}
                  </Avatar>
                ))}
                {assignedMentees.length > 3 && (
                  <Avatar
                    sx={{
                      width: 32,
                      height: 32,
                      bgcolor: theme.palette.action.selected,
                      fontWeight: 700,
                      fontSize: "0.75rem",
                    }}
                  >
                    +{assignedMentees.length - 3}
                  </Avatar>
                )}
              </Box>
            </Box>
          )}
        </Box>
      </Box>

      {/* Navigation Cards Grid */}
      <Box
        sx={{
          display: "grid",
          gridTemplateColumns: isMobile ? "1fr" : "repeat(2, 1fr)",
          gap: 4,
          maxWidth: "900px",
          margin: "0 auto",
        }}
      >
        <NavCard
          title="Dashboard"
          description="View your mentees overview, assignments, and track their progress at a glance"
          icon={
            <Users size={40} />
          }
          color="primary"
          onClick={() => navigate("/mentor/mentees")}
          metadata={`Managing ${assignedMentees.length} mentee${assignedMentees.length !== 1 ? 's' : ''}`}
        />

        <NavCard
          title="Mentee's Learning"
          description="Manage mentee tasks, set milestones, and guide their learning journey"
          icon={
            <BookMarked size={40} />
          }
          color="success"
          onClick={() => navigate("/mentees-learning")}
          metadata="Create and track learning tasks"
        />
      </Box>

      {/* Quick Stats Footer */}
      <Box
        sx={{
          mt: 8,
          pt: 4,
          borderTop: `1px solid ${theme.palette.divider}`,
          textAlign: "center",
        }}
      >
        <Typography variant="body2" color="text.secondary">
          {assignedMentees.length === 0 
            ? "You have no mentees assigned yet" 
            : `Keep up the great mentoring! You're guiding ${assignedMentees.length} mentee${assignedMentees.length !== 1 ? 's' : ''} to success`}
        </Typography>
      </Box>
    </Box>
  );
};

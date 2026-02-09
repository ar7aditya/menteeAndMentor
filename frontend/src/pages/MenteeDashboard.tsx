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
import { BookOpen, TrendingUp } from "lucide-react";
import { programService, userService } from "../api";
import { Mentee, Mentor, MentorshipProgram, MentorMapping } from "../types";

export const MenteeDashboard: React.FC = () => {
  const theme = useTheme();
  const navigate = useNavigate();
  const { currentUser } = useAuth();
  const isMobile = useMediaQuery(theme.breakpoints.down("md"));

  const [currentMentee, setCurrentMentee] = useState<Mentee | null>(null);
  const [mentor, setMentor] = useState<Mentor | null>(null);
  const [menteeProgram, setMenteeProgram] = useState<MentorshipProgram | null>(null);
  const [loading, setLoading] = useState(true);

  // Fetch mentee data from API
  useEffect(() => {
    const fetchMenteeData = async () => {
      if (!currentUser?.id) return;
      
      try {
        setLoading(true);
        
        // Get mentee profile
        const menteeData = await userService.getMenteeByUserId(currentUser.id);
        setCurrentMentee(menteeData);
        
        // Get program info
        if (menteeData.programId) {
          const programData = await programService.getProgramById(menteeData.programId);
          setMenteeProgram(programData);
        }
        
        // Get mentor from mappings
        const mappings = await programService.getMappingsByMentee(currentUser.id);
        if (mappings.length > 0 && mappings[0].mentorId) {
          const mentorData = await userService.getMentorByUserId(mappings[0].mentorId);
          setMentor(mentorData);
        }
      } catch (err) {
        console.error('Failed to fetch mentee data:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchMenteeData();
  }, [currentUser?.id]);

  const getInitials = (name: string): string =>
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
          Welcome back, <span style={{ color: theme.palette.primary.main }}>{currentUser?.name}</span>
        </Typography>
        <Typography
          variant="h6"
          color="text.secondary"
          fontWeight={400}
          sx={{ mb: 3 }}
        >
          Your mentorship journey awaits
        </Typography>

        {/* Mentor Card */}
        {mentor && (
          <Box
            sx={{
              display: "inline-flex",
              alignItems: "center",
              gap: 2,
              px: 3,
              py: 2,
              borderRadius: 3,
              backgroundColor: theme.palette.action.hover,
              border: `1px solid ${theme.palette.divider}`,
            }}
          >
            <Avatar
              sx={{
                width: 48,
                height: 48,
                bgcolor: theme.palette.primary.main,
                fontWeight: 700,
              }}
            >
              {getInitials(mentor.name)}
            </Avatar>
            <Box sx={{ textAlign: "left" }}>
              <Typography variant="caption" color="text.secondary">
                Your Mentor
              </Typography>
              <Typography variant="body2" fontWeight={600} color="text.primary">
                {mentor.name}
              </Typography>
            </Box>
          </Box>
        )}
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
          description="View your mentorship overview, progress tracking, and program details"
          icon={
            <TrendingUp size={40} />
          }
          color="primary"
          onClick={() => navigate("/dashboard")}
          metadata={menteeProgram?.name || "Your Program"}
        />

        <NavCard
          title="Learning Journey"
          description="Track tasks, milestones, and your development progress in detail"
          icon={
            <BookOpen size={40} />
          }
          color="success"
          onClick={() => navigate("/learning-journey")}
          metadata="View your complete learning path"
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
          {menteeProgram && `Currently in ${menteeProgram.name} • `}
          Status: {currentMentee?.status || "Active"}
        </Typography>
      </Box>
    </Box>
  );
};

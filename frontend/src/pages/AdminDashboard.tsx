import React, { useState, useEffect } from "react";
import {
  Box,
  Grid,
  Typography,
  useTheme,
  Chip,
  Avatar,
  Card as MUICard,
  CardContent,
  CircularProgress,
  Alert,
} from "@mui/material";
import { Card } from "../components/Card";
import { ProgressBar } from "../components/ProgressBar";
import { People, School, TrendingUp, CheckCircle } from "@mui/icons-material";
import { MentorshipProgram, MentorMapping, Mentee, Mentor, MenteeStatus } from "../types";
import { programService, userService } from "../api";

export const AdminDashboard: React.FC = () => {
  const theme = useTheme();

  // State with real API data
  const [programs, setPrograms] = useState<MentorshipProgram[]>([]);
  const [mappings, setMappings] = useState<MentorMapping[]>([]);
  const [mentees, setMentees] = useState<Mentee[]>([]);
  const [mentors, setMentors] = useState<Mentor[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Fetch data on mount
  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError(null);
        
        const [programsData, menteesData, mentorsData] = await Promise.all([
          programService.getAllPrograms(),
          userService.getAllMentees(),
          userService.getAllMentors(),
        ]);
        
        setPrograms(programsData);
        setMentees(menteesData);
        setMentors(mentorsData);
        
        // Fetch mappings for active programs
        const activePrograms = programsData.filter(p => p.isActive);
        const allMappings: MentorMapping[] = [];
        for (const program of activePrograms) {
          try {
            const programMappings = await programService.getMappingsByProgram(program.id);
            allMappings.push(...programMappings);
          } catch {
            // Some programs may not have mappings yet
          }
        }
        setMappings(allMappings);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Failed to load dashboard data');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const metrics = [
    {
      label: "Total Mentees",
      value: mentees.length,
      icon: <School fontSize="large" color="primary" />,
      change: "Active in programs",
    },
    {
      label: "Total Mentors",
      value: mentors.length,
      icon: <People fontSize="large" color="primary" />,
      change: "Available mentors",
    },
    {
      label: "Active Programs",
      value: programs.filter((p) => p.isActive).length,
      icon: <TrendingUp fontSize="large" color="primary" />,
      change: `${programs.length} total`,
    },
    {
      label: "Hired Mentees",
      value: mentees.filter((m) => m.status === MenteeStatus.Hired).length,
      icon: <CheckCircle fontSize="large" color="primary" />,
      change: "Successfully converted",
    },
  ];

  // Loading state
  if (loading) {
    return (
      <Box sx={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '50vh' }}>
        <CircularProgress />
      </Box>
    );
  }

  // Error state
  if (error) {
    return (
      <Box sx={{ p: 3 }}>
        <Alert severity="error">{error}</Alert>
      </Box>
    );
  }

  // Get mentees for a specific program
  const getMenteesForProgram = (programId: string) => {
    return mentees.filter((mentee) => mentee.programId === programId);
  };

  // Get mappings for a specific program
  const getMappingsForProgram = (programId: string) => {
    return mappings.filter((m) => m.programId === programId);
  };

  const getInitials = (name: string) =>
    name
      .split(" ")
      .map((n) => n[0])
      .join("")
      .toUpperCase();

  return (
    <Box>
      {/* Page Header */}
      <Box sx={{ mb: 4, mt: 3 }}>
        <Typography variant="h4" fontWeight={700} color="text.primary" mb={1}>
          Admin Dashboard
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Overview of mentorship programs, mentors, and mentees
        </Typography>
      </Box>

      {/* Metrics Grid */}
      <Grid container spacing={3} sx={{ mb: 4 }}>
        {metrics.map((metric, index) => (
          <Grid item xs={12} sm={6} md={3} key={index}>
            <Card title={metric.label}>
              <Box textAlign="center">
                {metric.icon}
                <Typography
                  variant="h3"
                  fontWeight={700}
                  color="primary"
                  my={1}
                >
                  {metric.value}
                </Typography>
                <Typography variant="caption" color="text.secondary">
                  {metric.change}
                </Typography>
              </Box>
            </Card>
          </Grid>
        ))}
      </Grid>

      {/* Active Programs Overview (Read-Only) */}
      <MUICard sx={{ mb: 4 }}>
        <CardContent>
          <Typography variant="h6" fontWeight={600} sx={{ mb: 3 }}>
            Active Mentorship Programs
          </Typography>

          <Grid container spacing={2}>
            {programs
              .filter((p) => p.isActive)
              .map((program) => (
                <Grid item xs={12} md={4} key={program.id}>
                  <Box
                    sx={{
                      p: 2,
                      backgroundColor: theme.palette.action.hover,
                      borderRadius: 2,
                      borderLeft: `4px solid ${theme.palette.success.main}`,
                    }}
                  >
                    <Typography
                      variant="subtitle1"
                      fontWeight={600}
                      color="primary"
                    >
                      {program.name}
                    </Typography>
                    <Typography
                      variant="caption"
                      color="text.secondary"
                      display="block"
                    >
                      {program.description}
                    </Typography>
                    <Box sx={{ mt: 1, display: "flex", gap: 1 }}>
                      <Chip
                        label={`${getMenteesForProgram(program.id).length} mentees`}
                        size="small"
                        variant="outlined"
                        color="primary"
                      />
                      <Chip
                        label={`${getMappingsForProgram(program.id).length} mapped`}
                        size="small"
                        variant="outlined"
                        color="success"
                      />
                    </Box>
                  </Box>
                </Grid>
              ))}
          </Grid>
        </CardContent>
      </MUICard>
    </Box>
  );
};

export default AdminDashboard;

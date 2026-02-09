import React, { useState, useEffect, useCallback } from "react";
import {
  Box,
  Grid,
  Card as MUICard,
  CardContent,
  Typography,
  useTheme,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  IconButton,
  Tooltip,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
  Chip,
  CircularProgress,
  Alert,
} from "@mui/material";
import {
  Edit as EditIcon,
  Delete as DeleteIcon,
  Add as AddIcon,
  ArrowBack as ArrowBackIcon,
} from "@mui/icons-material";
import { Card } from "../components/Card";
import { StatusBadge } from "../components/StatusBadge";
import { ProgressBar } from "../components/ProgressBar";
import { useAuth } from "../context/AuthContext";
import { Task, TaskStatus, TaskPriority, MenteeStatus, Mentee, MentorMapping, MentorshipProgram } from "../types";
import { programService, userService, taskService } from "../api";

type ViewMode = "list" | "details";

interface MenteeWithProgram {
  id: string;
  name: string;
  programName: string;
  status: MenteeStatus;
  department: string;
}

interface TaskFormData {
  title: string;
  description: string;
  dueDate: string;
  priority: TaskPriority;
  status: TaskStatus;
}

const initialTaskFormData: TaskFormData = {
  title: "",
  description: "",
  dueDate: "",
  priority: TaskPriority.Medium,
  status: TaskStatus.Pending,
};

export const MenteesLearningPage: React.FC = () => {
  const theme = useTheme();
  const { currentUser } = useAuth();
  const [viewMode, setViewMode] = useState<ViewMode>("list");
  const [selectedMentee, setSelectedMentee] =
    useState<MenteeWithProgram | null>(null);
  const [menteeTasks, setMenteeTasks] = useState<Task[]>([]);
  const [openTaskDialog, setOpenTaskDialog] = useState(false);
  const [openDeleteConfirm, setOpenDeleteConfirm] = useState(false);
  const [editingTaskId, setEditingTaskId] = useState<string | null>(null);
  const [deleteTaskId, setDeleteTaskId] = useState<string | null>(null);
  const [taskFormData, setTaskFormData] =
    useState<TaskFormData>(initialTaskFormData);
  
  const [assignedMentees, setAssignedMentees] = useState<MenteeWithProgram[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Fetch assigned mentees on mount
  useEffect(() => {
    const fetchAssignedMentees = async () => {
      if (!currentUser?.id) return;
      
      try {
        setLoading(true);
        setError(null);
        
        // Get mappings for this mentor
        const mappings = await programService.getMappingsByMentor(currentUser.id);
        
        // Get all mentees and programs
        const [menteesData, programsData] = await Promise.all([
          userService.getAllMentees(),
          programService.getAllPrograms(),
        ]);
        
        // Map mentees with program info
        const menteesList: MenteeWithProgram[] = mappings
          .map((mapping) => {
            const mentee = menteesData.find((m) => m.id === mapping.menteeId);
            const program = programsData.find((p) => p.id === mentee?.programId);
            return mentee
              ? {
                  id: mentee.id,
                  name: mentee.name,
                  programName: program?.name || 'Unknown Program',
                  status: mentee.status,
                  department: mentee.department,
                }
              : null;
          })
          .filter((m) => m !== null) as MenteeWithProgram[];
        
        setAssignedMentees(menteesList);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Failed to load mentees');
      } finally {
        setLoading(false);
      }
    };

    fetchAssignedMentees();
  }, [currentUser?.id]);

  // Handle mentee selection
  const handleMenteeSelect = async (mentee: MenteeWithProgram) => {
    setSelectedMentee(mentee);
    setViewMode("details");
    
    // Fetch tasks from API
    try {
      const tasks = await taskService.getTasksByMentee(mentee.id);
      setMenteeTasks(tasks);
    } catch (err) {
      console.error('Failed to fetch tasks:', err);
      setMenteeTasks([]);
    }
  };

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

  // Handle back to mentees list
  const handleBackToMentees = () => {
    setViewMode("list");
    setSelectedMentee(null);
    setMenteeTasks([]);
    setTaskFormData(initialTaskFormData);
    setEditingTaskId(null);
  };

  // Handle open task dialog
  const handleOpenTaskDialog = (task?: Task) => {
    if (task) {
      setEditingTaskId(task.id);
      setTaskFormData({
        title: task.title,
        description: task.description,
        dueDate: task.dueDate,
        priority: task.priority,
        status: task.status,
      });
    } else {
      setEditingTaskId(null);
      setTaskFormData(initialTaskFormData);
    }
    setOpenTaskDialog(true);
  };

  // Handle close task dialog
  const handleCloseTaskDialog = () => {
    setOpenTaskDialog(false);
    setTaskFormData(initialTaskFormData);
    setEditingTaskId(null);
  };

  // Handle save task
  const handleSaveTask = () => {
    if (!taskFormData.title.trim()) {
      alert("Task title is required");
      return;
    }

    if (editingTaskId) {
      // Update existing task
      setMenteeTasks((prev) =>
        prev.map((t) =>
          t.id === editingTaskId ? { ...t, ...taskFormData } : t,
        ),
      );
    } else {
      // Create new task
      const newTask: Task = {
        id: `task${Date.now()}`,
        title: taskFormData.title,
        description: taskFormData.description,
        status: taskFormData.status,
        priority: taskFormData.priority,
        dueDate: taskFormData.dueDate,
        progress: 0,
        assignedTo: selectedMentee?.id || "",
        createdBy: currentUser?.id || "",
        createdAt: new Date().toISOString().split("T")[0],
      };
      setMenteeTasks((prev) => [...prev, newTask]);
    }

    handleCloseTaskDialog();
  };

  // Handle open delete confirmation
  const handleOpenDeleteConfirm = (taskId: string) => {
    setDeleteTaskId(taskId);
    setOpenDeleteConfirm(true);
  };

  // Handle delete task
  const handleDeleteTask = () => {
    if (deleteTaskId) {
      setMenteeTasks((prev) => prev.filter((t) => t.id !== deleteTaskId));
    }
    setOpenDeleteConfirm(false);
    setDeleteTaskId(null);
  };

  // Render mentee list view
  const renderMenteeListView = () => (
    <Box maxWidth="lg" mx="auto" px={{ xs: 2, md: 4 }} py={4}>
      {/* Page Header */}
      <Box sx={{ mb: 4 }}>
        <Typography variant="h4" fontWeight={700} color="text.primary">
          Mentee's Learning
        </Typography>
        <Typography variant="body2" color="text.secondary">
          Select a mentee to manage their learning tasks
        </Typography>
      </Box>

      {/* Mentees Grid */}
      {assignedMentees.length > 0 ? (
        <Grid container spacing={3}>
          {assignedMentees.map((mentee) => (
            <Grid item xs={12} sm={6} md={4} key={mentee.id}>
              <MUICard
                sx={{
                  cursor: "pointer",
                  height: "100%",
                  transition: "all 0.3s ease",
                  "&:hover": {
                    boxShadow: 6,
                    transform: "translateY(-4px)",
                    backgroundColor: theme.palette.action.hover,
                  },
                }}
                onClick={() => handleMenteeSelect(mentee)}
              >
                <CardContent>
                  <Typography
                    variant="h6"
                    fontWeight={700}
                    color="primary.main"
                    gutterBottom
                  >
                    {mentee.name}
                  </Typography>

                  <Typography
                    variant="body2"
                    color="text.secondary"
                    sx={{ mb: 1 }}
                  >
                    <strong>Program:</strong> {mentee.programName}
                  </Typography>

                  <Typography
                    variant="body2"
                    color="text.secondary"
                    sx={{ mb: 2 }}
                  >
                    <strong>Department:</strong> {mentee.department}
                  </Typography>

                  <Box sx={{ display: "flex", gap: 1, alignItems: "center" }}>
                    <Typography variant="caption" color="text.secondary">
                      Status:
                    </Typography>
                    <StatusBadge status={mentee.status} size="small" />
                  </Box>
                </CardContent>
              </MUICard>
            </Grid>
          ))}
        </Grid>
      ) : (
        <Card>
          <Box sx={{ textAlign: "center", py: 6 }}>
            <Typography variant="body1" color="text.secondary">
              No mentees assigned yet
            </Typography>
          </Box>
        </Card>
      )}
    </Box>
  );

  // Render mentee details and task management view
  const renderDetailsView = () => (
    <Box maxWidth="lg" mx="auto" px={{ xs: 2, md: 4 }} py={4}>
      {/* Back Button */}
      <Button
        startIcon={<ArrowBackIcon />}
        onClick={handleBackToMentees}
        sx={{ mb: 3 }}
      >
        Back to Mentees
      </Button>

      {/* Mentee Info Card */}
      {selectedMentee && (
        <Card title={`${selectedMentee.name}'s Learning Tasks`} sx={{ mb: 4 }}>
          <Grid container spacing={2}>
            <Grid item xs={12} sm={6}>
              <Typography variant="body2" color="text.secondary">
                Program
              </Typography>
              <Typography variant="h6" fontWeight={600}>
                {selectedMentee.programName}
              </Typography>
            </Grid>
            <Grid item xs={12} sm={6}>
              <Typography variant="body2" color="text.secondary">
                Department
              </Typography>
              <Typography variant="h6" fontWeight={600}>
                {selectedMentee.department}
              </Typography>
            </Grid>
            <Grid item xs={12} sm={6}>
              <Typography variant="body2" color="text.secondary">
                Status
              </Typography>
              <Box sx={{ mt: 0.5 }}>
                <StatusBadge status={selectedMentee.status} size="small" />
              </Box>
            </Grid>
          </Grid>
        </Card>
      )}

      {/* Tasks Management Card */}
      <Card
        title={`Tasks (${menteeTasks.length})`}
        action={
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={() => handleOpenTaskDialog()}
            size="small"
          >
            Add Task
          </Button>
        }
      >
        {menteeTasks.length > 0 ? (
          <TableContainer component={Paper} sx={{ mt: 2 }}>
            <Table>
              <TableHead>
                <TableRow sx={{ backgroundColor: theme.palette.action.hover }}>
                  <TableCell
                    sx={{ fontWeight: 600, color: theme.palette.text.primary }}
                  >
                    Title
                  </TableCell>
                  <TableCell
                    sx={{ fontWeight: 600, color: theme.palette.text.primary }}
                  >
                    Status
                  </TableCell>
                  <TableCell
                    sx={{ fontWeight: 600, color: theme.palette.text.primary }}
                  >
                    Priority
                  </TableCell>
                  <TableCell
                    sx={{ fontWeight: 600, color: theme.palette.text.primary }}
                  >
                    Due Date
                  </TableCell>
                  <TableCell
                    sx={{ fontWeight: 600, color: theme.palette.text.primary }}
                  >
                    Progress
                  </TableCell>
                  <TableCell
                    align="center"
                    sx={{ fontWeight: 600, color: theme.palette.text.primary }}
                  >
                    Actions
                  </TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {menteeTasks.map((task) => (
                  <TableRow key={task.id} hover>
                    <TableCell>
                      <Box>
                        <Typography variant="body2" fontWeight={600}>
                          {task.title}
                        </Typography>
                        <Typography
                          variant="caption"
                          color="text.secondary"
                          sx={{ display: "block", mt: 0.5 }}
                        >
                          {task.description}
                        </Typography>
                      </Box>
                    </TableCell>
                    <TableCell>
                      <StatusBadge status={task.status} size="small" />
                    </TableCell>
                    <TableCell>
                      <Chip
                        label={task.priority}
                        size="small"
                        color={
                          task.priority === TaskPriority.Critical
                            ? "error"
                            : task.priority === TaskPriority.High
                              ? "warning"
                              : "default"
                        }
                      />
                    </TableCell>
                    <TableCell>
                      {new Date(task.dueDate).toLocaleDateString()}
                    </TableCell>
                    <TableCell>
                      <Box
                        sx={{ display: "flex", alignItems: "center", gap: 1 }}
                      >
                        <ProgressBar value={task.progress} height={6} />
                        <Typography variant="caption">
                          {task.progress}%
                        </Typography>
                      </Box>
                    </TableCell>
                    <TableCell align="center">
                      <Tooltip title="Edit">
                        <IconButton
                          size="small"
                          onClick={() => handleOpenTaskDialog(task)}
                        >
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Delete">
                        <IconButton
                          size="small"
                          onClick={() => handleOpenDeleteConfirm(task.id)}
                        >
                          <DeleteIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </TableContainer>
        ) : (
          <Box sx={{ textAlign: "center", py: 4 }}>
            <Typography variant="body2" color="text.secondary">
              No tasks assigned yet. Click "Add Task" to create one.
            </Typography>
          </Box>
        )}
      </Card>

      {/* Task Form Dialog */}
      <Dialog
        open={openTaskDialog}
        onClose={handleCloseTaskDialog}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle>
          {editingTaskId ? "Edit Task" : "Create New Task"}
        </DialogTitle>
        <DialogContent
          sx={{ display: "flex", flexDirection: "column", gap: 2, pt: 2 }}
        >
          <TextField
            label="Task Title"
            fullWidth
            value={taskFormData.title}
            onChange={(e) =>
              setTaskFormData({ ...taskFormData, title: e.target.value })
            }
            placeholder="e.g., Complete React Module"
          />
          <TextField
            label="Description"
            fullWidth
            multiline
            rows={3}
            value={taskFormData.description}
            onChange={(e) =>
              setTaskFormData({ ...taskFormData, description: e.target.value })
            }
            placeholder="Enter task description"
          />
          <TextField
            label="Due Date"
            type="date"
            fullWidth
            InputLabelProps={{ shrink: true }}
            value={taskFormData.dueDate}
            onChange={(e) =>
              setTaskFormData({ ...taskFormData, dueDate: e.target.value })
            }
          />
          <FormControl fullWidth>
            <InputLabel>Priority</InputLabel>
            <Select
              value={taskFormData.priority}
              label="Priority"
              onChange={(e) =>
                setTaskFormData({
                  ...taskFormData,
                  priority: e.target.value as TaskPriority,
                })
              }
            >
              <MenuItem value={TaskPriority.Low}>Low</MenuItem>
              <MenuItem value={TaskPriority.Medium}>Medium</MenuItem>
              <MenuItem value={TaskPriority.High}>High</MenuItem>
              <MenuItem value={TaskPriority.Critical}>Critical</MenuItem>
            </Select>
          </FormControl>
          <FormControl fullWidth>
            <InputLabel>Status</InputLabel>
            <Select
              value={taskFormData.status}
              label="Status"
              onChange={(e) =>
                setTaskFormData({
                  ...taskFormData,
                  status: e.target.value as TaskStatus,
                })
              }
            >
              <MenuItem value={TaskStatus.Pending}>Pending</MenuItem>
              <MenuItem value={TaskStatus.InProgress}>In Progress</MenuItem>
              <MenuItem value={TaskStatus.Completed}>Completed</MenuItem>
              <MenuItem value={TaskStatus.Blocked}>Blocked</MenuItem>
            </Select>
          </FormControl>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleCloseTaskDialog}>Cancel</Button>
          <Button variant="contained" onClick={handleSaveTask}>
            {editingTaskId ? "Update" : "Create"}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Delete Confirmation Dialog */}
      <Dialog
        open={openDeleteConfirm}
        onClose={() => setOpenDeleteConfirm(false)}
      >
        <DialogTitle>Delete Task</DialogTitle>
        <DialogContent>
          <Typography>Are you sure you want to delete this task?</Typography>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpenDeleteConfirm(false)}>Cancel</Button>
          <Button variant="contained" color="error" onClick={handleDeleteTask}>
            Delete
          </Button>
        </DialogActions>
      </Dialog>
    </Box>
  );

  return viewMode === "list" ? renderMenteeListView() : renderDetailsView();
};

export default MenteesLearningPage;

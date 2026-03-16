package com.example.crm.controller;
import com.example.crm.model.*;
import com.example.crm.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Arrays;

@Controller
public class HomeController {

    @Autowired private UserRepository userRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private BehavioralRepository behavioralRepository; 
    @Autowired private EmployeeRepository employeeRepository; 
    @Autowired private IntegrationRepository integrationRepository;

    // --- TRACKING SERVICE ---
    public void trackActivity(String userId, String action, String riskLevel) {
        behavioralRepository.save(new BehavioralData(userId, action, riskLevel));
    }

    // --- LIVE API ENDPOINT (Sentiment Analysis) ---
    @GetMapping("/api/sentiment-live")
    @ResponseBody
    public List<BehavioralData> getLiveSentimentData() {
        return behavioralRepository.findTop10ByOrderByTimestampDesc();
    }

    // --- PUBLIC & AUTH ROUTES ---
    @GetMapping("/") public String home() { return "index"; }
    @GetMapping("/login") public String login(Model model) { model.addAttribute("title", "Login - Insight360"); return "login"; }
    @GetMapping("/logout") public String logout(HttpSession session) { session.invalidate(); return "redirect:/login"; }

    // --- PRODUCT & DASHBOARD ROUTES ---
    @GetMapping("/products/client-intelligence")
    public String clientIntelligence(Model model) { 
        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("features", Arrays.asList(
            new FeatureDto("bx-chip", "Behavioral Tracking", "Neural analysis of user interaction patterns."),
            new FeatureDto("bx-pulse", "Sentiment Analysis", "Processing real-time feedback signals."),
            new FeatureDto("bx-target-lock", "Predictive Churn", "High-probability risk detection metrics.")
        ));
        return "client-intelligence"; 
    }

    @GetMapping("/products/behavioral-tracking")
    public String behavioralTracking(Model model) {
        model.addAttribute("activities", behavioralRepository.findAll());
        return "behavioural-tracking";
    }

    @GetMapping("/products/sentiment-analysis")
    public String sentimentAnalysis() {
        return "sentiment-analysis";
    }

    // --- MARKETPLACE & INTEGRATIONS ---
    @GetMapping("/marketplace")
    public String marketplace(Model model) {
        model.addAttribute("integrations", integrationRepository.findAll());
        return "index"; 
    }

    @PostMapping("/admin/saveIntegration")
    public String saveIntegration(@RequestParam String name, @RequestParam String description, 
                                  @RequestParam String category, @RequestParam String imageUrl) {
        Integration integration = new Integration();
        integration.setName(name);
        integration.setDescription(description);
        integration.setCategory(category);
        integration.setImageUrl(imageUrl);
        integration.setRating(5.0);
        integration.setReviewCount(0);
        integrationRepository.save(integration);
        return "redirect:/marketplace";
    }

    @GetMapping("/admin/deleteIntegration/{id}")
    public String deleteIntegration(@PathVariable("id") Long id) {
        integrationRepository.deleteById(id);
        return "redirect:/marketplace";
    }

    // --- ADMIN DASHBOARD ---
    @GetMapping("/admin/dashboard")
    public String adminDashboard(@RequestParam(name = "tab", defaultValue = "Ongoing") String tab, Model model) {
        List<Task> allTasks = taskRepository.findAll();
        model.addAttribute("tasks", allTasks.stream().filter(t -> t.getStatus().equalsIgnoreCase(tab)).collect(Collectors.toList()));
        model.addAttribute("activeTab", tab);
        model.addAttribute("recentActivities", behavioralRepository.findTop10ByOrderByTimestampDesc());
        return "tasks"; 
    }

    // --- AUTH ACTIONS ---
    @PostMapping("/LoginValidate")
    public String loginValidate(@RequestParam String userRole, @RequestParam String loginName, @RequestParam String password, HttpSession session, Model model) {
        User user = userRepository.findByLoginName(loginName);
        if (user != null && user.getPassword().equals(password) && user.getUserRole().equalsIgnoreCase(userRole)) {
            session.setAttribute("userRole", user.getUserRole());
            session.setAttribute("userName", user.getLoginName());
            trackActivity(loginName, "System Login", "Low");
            return user.getUserRole().equalsIgnoreCase("Administrator") ? "redirect:/admin/dashboard" : "redirect:/manager/dashboard";
        }
        model.addAttribute("error", "Invalid Credentials!");
        return "login"; 
    }

    // --- ACTIONS: SAVE & DELETE ---
    @PostMapping("/admin/saveTask")
    public String saveTask(@RequestParam String taskName, @RequestParam String deadline, @RequestParam String responsible, @RequestParam String priority) {
        Task task = new Task(); task.setTaskName(taskName); task.setDeadline(LocalDate.parse(deadline)); task.setResponsible(responsible); task.setPriority(priority); task.setStatus("Ongoing"); taskRepository.save(task);
        trackActivity("Admin", "Task Created: " + taskName, "Low");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/saveClient")
    public String saveClient(@RequestParam String fullName, @RequestParam String email, 
                             @RequestParam String company, @RequestParam String phone) {
        Client client = new Client(); 
        client.setFullName(fullName); 
        client.setEmail(email); 
        client.setCompany(company); 
        client.setPhone(phone); 
        client.setStatus("Pending-Call"); 
        client.setNextFollowUpDate(LocalDate.now().plusMonths(1));
        clientRepository.save(client);
        trackActivity("Admin", "New Lead/Patient Added: " + fullName, "Low");
        return "redirect:/admin/crm";
    }

    @PostMapping("/admin/saveProject")
    public String saveProject(@RequestParam String projectName, @RequestParam String description) {
        Project project = new Project();
        project.setProjectName(projectName);
        project.setDescription(description);
        project.setProgress(0);
        project.setTaskCount(0);
        project.setStatus("Active");
        projectRepository.save(project);
        trackActivity("Admin", "Project Created: " + projectName, "Low");
        return "redirect:/admin/projects";
    }

    @PostMapping("/admin/saveEmployee")
    public String saveEmployee(@ModelAttribute Employee employee) {
        employee.setStatus("Active");
        employeeRepository.save(employee);
        trackActivity("Admin", "Employee Added: " + employee.getLoginName(), "Low");
        return "redirect:/admin/employees";
    }

    @GetMapping("/admin/deleteClient/{id}") 
    public String deleteClient(@PathVariable("id") Long id) { 
        clientRepository.deleteById(id); 
        trackActivity("Admin", "Client Deleted", "Critical");
        return "redirect:/admin/crm"; 
    }

    @GetMapping("/admin/deleteEmployee/{id}") 
    public String deleteEmployee(@PathVariable("id") Long id) { 
        employeeRepository.deleteById(id); 
        return "redirect:/admin/employees"; 
    }

    @GetMapping("/admin/deleteProject/{id}") 
    public String deleteProject(@PathVariable("id") Long id) { 
        projectRepository.deleteById(id); 
        return "redirect:/admin/projects"; 
    }

    // --- NAVIGATION ---
    @GetMapping("/admin/projects") public String adminProjects(Model model) { model.addAttribute("projects", projectRepository.findAll()); return "projects"; }
    @GetMapping("/admin/crm") public String adminCrm(Model model) { model.addAttribute("clients", clientRepository.findAll()); return "crm"; }
    @GetMapping("/admin/employees") 
    public String adminEmployees(Model model) { 
        model.addAttribute("employees", employeeRepository.findAll()); 
        model.addAttribute("employee", new Employee()); 
        return "admin-employees"; 
    }

    // --- MANAGER DASHBOARD (UPDATED) ---
    @GetMapping("/manager/dashboard")
    public String managerDashboard(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equalsIgnoreCase("Manager")) return "redirect:/login";
        
        LocalDate today = LocalDate.now();
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("projects", projectRepository.findAll());
        model.addAttribute("tasks", taskRepository.findAll());
        
        // Calling Analytics
        List<Client> todayCalls = clientRepository.findByNextFollowUpDate(today);
        model.addAttribute("pendingCalls", todayCalls.size());
        model.addAttribute("todayCalls", todayCalls);
        
        return "manager-dashboard"; 
    }

    // 1-Click Follow-up Automation
    @PostMapping("/manager/complete-call")
    public String completeCall(@RequestParam Long clientId) {
        Client client = clientRepository.findById(clientId).orElse(null);
        if (client != null) {
            client.setNextFollowUpDate(LocalDate.now().plusMonths(1));
            client.setStatus("Followed-up");
            clientRepository.save(client);
        }
        return "redirect:/manager/dashboard";
    }

    @GetMapping("/manager/calling-management")
    public String managerCalling(HttpSession session, Model model) {
        if (session.getAttribute("userRole") == null) return "redirect:/login";
        LocalDate today = LocalDate.now();
        model.addAttribute("todayCalls", clientRepository.findByNextFollowUpDate(today));
        return "calling-management";
    }
    
 // --- MANAGER CLIENT DIRECTORY (NEW) ---
    @GetMapping("/manager/crm")
    public String managerCrm(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equalsIgnoreCase("Manager")) return "redirect:/login";
        
        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("userName", session.getAttribute("userName"));
        return "manager-crm"; 
    }

    // --- MANAGER SAVE CLIENT (NEW) ---
    @PostMapping("/manager/saveClient")
    public String managerSaveClient(@RequestParam String fullName, @RequestParam String email, 
                                    @RequestParam String company, @RequestParam String phone) {
        Client client = new Client(); 
        client.setFullName(fullName); 
        client.setEmail(email); 
        client.setCompany(company); 
        client.setPhone(phone); 
        client.setStatus("Pending-Call"); 
        client.setNextFollowUpDate(LocalDate.now().plusMonths(1));
        
        clientRepository.save(client);
        trackActivity("Manager", "New Client Added: " + fullName, "Low");
        return "redirect:/manager/crm"; 
    }

    @GetMapping("/manager/projects")
    public String managerProjects(HttpSession session, Model model) {
        if (session.getAttribute("userRole") == null) return "redirect:/login";
        model.addAttribute("projects", projectRepository.findAll());
        return "manager-projects"; 
    }

    @GetMapping("/manager/employees")
    public String managerEmployees(HttpSession session, Model model) {
        String role = (String) session.getAttribute("userRole");
        if (role == null || !role.equalsIgnoreCase("Manager")) return "redirect:/login";
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("userName", session.getAttribute("userName"));
        return "team-history"; 
    }
}

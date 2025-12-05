package com.smart.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;

import jakarta.servlet.http.HttpSession;

@Controller
public class ContactController {
   @Autowired
private UserRepository userRepository;


    @Autowired
    private ContactRepository contactRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("title", "Dashboard - Contacts");
        model.addAttribute("contacts", contactRepository.findAll());
        return "dashboard";
    }


    // SEARCH CONTACTS
   @GetMapping("/search")
public String searchContacts(@RequestParam("keyword") String keyword, Model model) {

    List<Contact> results = contactRepository.searchByFirstName(keyword);

    model.addAttribute("title", "Search Results");
    model.addAttribute("contacts", results);

    if (results.isEmpty()) {
        model.addAttribute("noResult", "No contact found with name: " + keyword);
    }

    return "dashboard";
}



    // Show Add Contact Form
    @GetMapping("/add-contact")
    public String showAddContactForm(Model model) {
        model.addAttribute("title", "Add Contact");
        model.addAttribute("contact", new Contact());
        return "add-contact";
    }

    // Handle Contact Form Submission
@PostMapping("/save-contact")
public String saveContact(
        @ModelAttribute("contact") Contact contact,
        @RequestParam("contactImage") MultipartFile file,
        Model model, 
        HttpSession session) {

    try {


        // 🔥 1. Check for duplicate phone
        Contact existingPhone = contactRepository.findByPhone(contact.getPhone());

        if (existingPhone != null) {
            model.addAttribute("contact", contact);
            model.addAttribute("msg", "This phone number already exists!");
            return "add-contact";  // stay on same page
        }

        // 🔥 2. Validate phone number length
        if (!contact.getPhone().matches("^[0-9]{10}$")) {
            model.addAttribute("contact", contact);
            model.addAttribute("msg", "Phone number must be exactly 10 digits!");
            return "add-contact";  
        }

        // 3. Handle image upload
        if (!file.isEmpty()) {

            // 1. Correct runtime static/image folder
            String uploadDir = new ClassPathResource("static/image/").getFile().getAbsolutePath();

            // 2. File name
            String fileName = file.getOriginalFilename();

            // 3. FIXED PATH (adds slash correctly)
            Path path = Paths.get(uploadDir, fileName);

            // 4. Save image
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

            contact.setImage(fileName);

        } else {
            contact.setImage("default.png");
        }

        // 5. Save to DB
        contactRepository.save(contact);

        session.setAttribute("msg", "Contact Added Successfully!");

    } catch (Exception e) {
        e.printStackTrace();
        session.setAttribute("msg", "Error adding contact: " + e.getMessage());
    }

    return "redirect:/dashboard";
}

     

    /// SHOW SINGLE CONTACT DETAILS
        @GetMapping("/contact/{cid}")
public String showContactDetails(@PathVariable("cid") int cid, Model model) {

    Contact contact = contactRepository.findById(cid).orElse(null);

    if (contact == null) {
        model.addAttribute("error", "Contact not found!");
        return "error";
    }

    model.addAttribute("contact", contact);
    model.addAttribute("title", "Contact Details");

    return "contact-details";   // file name
}


// EDIT CONTACT FORM

@GetMapping("/contact/edit/{cid}")
public String editContact(
        @PathVariable("cid") int cid,
        Model model) {

    Contact contact = contactRepository.findById(cid).orElse(null);

    if (contact == null) {
        model.addAttribute("error", "Contact not found!");
        return "error";
    }

    model.addAttribute("title", "Edit Contact");
    model.addAttribute("contact", contact);

    return "edit-contact";    // >>> create this page
}


// UPDATE CONTACT HANDLER 
@PostMapping("/contact/update/{cid}")
public String updateContact(
        @PathVariable("cid") int cid,
        @ModelAttribute("contact") Contact contact,
        HttpSession session) {

    // Fetch old contact
    Contact old = contactRepository.findById(cid).orElse(null);

    if (old == null) {
        session.setAttribute("message", "Contact not found!");
        return "redirect:/show-contacts";
    }

    // Update fields
    old.setName(contact.getName());
    old.setSecondName(contact.getSecondName());
    old.setEmail(contact.getEmail());
    old.setPhone(contact.getPhone());
    old.setWork(contact.getWork());
    old.setDescription(contact.getDescription());

    // Save updated contact
    contactRepository.save(old);

    session.setAttribute("message", "Contact updated successfully!");

    // Redirect back to single contact page
    return "redirect:/contact/" + cid;
}


// DELETE CONTACT
@GetMapping("/contact/delete/{cid}")
public String deleteContact(@PathVariable("cid") int cid,
                            HttpSession session) {

    try {
        contactRepository.deleteById(cid);
        session.setAttribute("message", "Contact deleted successfully!");
    } catch (Exception e) {
        session.setAttribute("message", "Error deleting contact!");
    }

    return "redirect:/dashboard";   // redirect to contacts list
}




    
}

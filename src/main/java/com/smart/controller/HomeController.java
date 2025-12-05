package com.smart.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;


@Controller
class HomeController {

    /* @Autowired
    private  UserRepository userRepository;

    @GetMapping("/test")
    @ResponseBody
    
    public String test() {

        User user = new User();
        user.setName("Vishwa");
        user.setEmail("vishwa@example.com");
        userRepository.save(user);
        return "working";
    } */

        @Autowired
        private UserRepository userRepository;

        /*  Home Controller */
        @RequestMapping("/home")
        public String home(Model model) {
             model.addAttribute("title", "Home - Smart Contact Manager");
            return "home";
        }

        /*  About Controller */
        @RequestMapping("/about")
        public String about(Model model) {
             model.addAttribute("title", "About - Smart Contact Manager");
            return "about";
        }
    
        /*  Signup Controller */
        @RequestMapping("/signup")
        public String signup(Model model) {
            model.addAttribute("title", "Signup - Smart Contact Manager");
            model.addAttribute("user", new User());
            return "signup";
        }

        /*  handler for Registering User */
        @RequestMapping(value="/do_register", 
        method=RequestMethod.POST)
        public String registerUser(@ModelAttribute("user")User user , 
        @RequestParam(value="agreement", 
        defaultValue="false") boolean agreement,
         Model model, 
        HttpSession session
        ) 
        {

            try{
                
            if(!agreement) {
                System.out.println("You have not agreed the terms and conditions");
                throw new Exception("You have not agreed the terms and conditions");
            }
            user.setRole("ROLE_USER");
            user.setEnabled(true);

            System.out.println("Agreement: " + agreement);
            System.out.println("User: " + user);

            User result = this.userRepository.save(user);
            model.addAttribute("user", new User());
            // Success message
            session.setAttribute("message", new Message("Successfully registered !! Please login.", "alert-success"));

            return "signup";
            }
            catch(Exception e) {
                e.printStackTrace();
                model.addAttribute("user", user);
               // Error message
                session.setAttribute("message",new Message("Something went wrong. Please Try again later !! ", "alert-danger"));

                return "signup";

            }

          
             
            
        }
}
package com.example.webapp.controllers;

import com.example.webapp.dto.ClientDTO;
import com.example.webapp.models.Client;
import com.example.webapp.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import javax.naming.Binding;
import java.util.Date;

@Controller
@RequestMapping("/clients")
public class ClientController {

    @Autowired
    private ClientRepository clientRepo;

    @GetMapping({"", "/"})
    public String getClients(Model model) {
        var clients = clientRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        model.addAttribute("clients", clients);
        return "clients/index";
    }

    @GetMapping("/create")
    public String createClient(Model model) {
        model.addAttribute("clientDTO", new ClientDTO()); // Utilisez ClientDTO avec majuscule
        return "clients/create"; // Cette vue correspond à votre fichier HTML
    }
    @PostMapping("/create")
    public String createClient(@Valid @ModelAttribute ClientDTO clientDTO,
        BindingResult result) {
        if (clientRepo.findByEmail(clientDTO.getEmail()) != null) {
            result.addError(
                    new FieldError("clientDT0", "email", clientDTO.getEmail()
                            , false, null, null, "Email address is already used")
            );
        }
        if (result.hasErrors()) {
            return "redirect:/clients";
        }
        Client client = new Client();
        client.setFirstName(clientDTO.getFirstName());
        client.setEmail(clientDTO.getEmail());
        client.setPhone(clientDTO.getPhone());
        client.setAddress(clientDTO.getAddress());
        client.setStatus(clientDTO.getStatus());
        client.setCreatedAt(new Date());

        clientRepo.save(client);

        return "redirect:/clients";
    }

    @GetMapping("/edit")
    public String editClient(Model model, @RequestParam int id) {
        Client client =clientRepo.findById(id).orElse(null);
        if (client == null){
            return "rediret:/clients";
        }

        ClientDTO clientDTO = new ClientDTO();
        clientDTO.setFirstName(client.getFirstName());
        clientDTO.setLastName(client.getLastName());
        clientDTO.setEmail(client.getEmail());
        clientDTO.setPhone(client.getPhone());
        clientDTO.setAddress(client.getAddress());
        clientDTO.setStatus(client.getStatus());

        model.addAttribute("client", client);
        model.addAttribute("clientDTO", clientDTO);
        return "clients/edit";
    }

    @PostMapping("/edit")
    public String editClient(
            Model model,
            @RequestParam int id,
            @Valid @ModelAttribute ClientDTO clientDTO,
            BindingResult result
    ) {

        Client client = clientRepo.findById(id).orElse(null);
        if (client == null){
            return "redirect:/clients";
        }
        model.addAttribute("client", client);
        if (result.hasErrors()){
            return "clients/edit";
        }

        // Update clients details
        client.setFirstName(clientDTO.getFirstName());
        client.setLastName(clientDTO.getLastName());
        client.setEmail(clientDTO.getEmail());
        client.setPhone(clientDTO.getPhone());
        client.setStatus(clientDTO.getStatus());
        client.setAddress(clientDTO.getAddress());

        try {
            clientRepo.save(client);
        }
        catch (Exception ex){
            result.addError(
                    new FieldError("clientDTO", "email", clientDTO.getEmail()
                            ,false, null, null , "Email adress is already used")
                    );
                    return "client/edit";
        }

        return "redirect:/clients";
    }

    @GetMapping("/delete")
    public String deleteClient(@RequestParam int id) {
        Client client = clientRepo.findById(id).orElse(null);
        if(client !=null){
            clientRepo.delete(client);
        }
        return "redirect:/client";
    }
}
package dwsc.sampleprojectmicro.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import dwsc.sampleprojectmicro.domain.User;
import dwsc.sampleprojectmicro.domain.Users;
import dwsc.sampleprojectmicro.service.UserService;

@Controller
@RequestMapping("/users")
public class UserController {

	@Autowired
	private UserService userService;

	// Lista en formato JSON
	// @ResponseBody para indicar que este método devuelve datos, no una vista
	@GetMapping(produces = "application/json")
	public @ResponseBody ResponseEntity<Users> getAllUsersJson() {
		Users users = userService.getUsersFromDB();
		return ResponseEntity.ok(users);
	}

	// Lista en tabla HTML. Devuelve un String que coincide con el nombre del
	// archivo en /templates
	@GetMapping("/table")
	public String getAllUsersTable(Model model) {
		Users users = userService.getUsersFromDB();
		// Anadimos la lista al modelo para que Thymeleaf la lea
		model.addAttribute("users", users);
		return "usertemplate"; // Busca src/main/resources/templates/usertemplate.html
	}

	// Obtener un usuario particular en JSON
	@GetMapping(value = "/{username}", produces = "application/json")
	public @ResponseBody ResponseEntity<User> getUserJson(@PathVariable("username") String username) {
		User user = userService.getUserByUsername(username);
		if (user == null) {
			// Si el usuario no existe en la DB, devolvemos 404
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		// Si existe, devolvemos 200 OK con el objeto User
		return ResponseEntity.ok(user);
	}

	// Visualizar datos de un usuario en formato ficha HTML
	@GetMapping("/view/{username}")
	public String getUserDetail(@PathVariable("username") String username, Map<String, Object> model) {
		User user = userService.getUserByUsername(username);
		if (user == null) {
			return "error"; // Vista de error en caso de no encontrar el usuario
		}
		// Pasamos el usuario al modelo para mostrarlo en la capa HTML
		model.put("user", user);
		return "userdetails"; // Retorna la plantilla con diseno de ficha individual
	}

	// Insertar un nuevo usuario con validacion de duplicados
	@PostMapping(consumes = "application/json", produces = "application/json")
	public @ResponseBody ResponseEntity<String> addUser(@RequestBody User user) {
		boolean inserted = userService.insertUser(user);

		if (!inserted) {
			// Error 409 si el username o DNI ya estan registrados
			return new ResponseEntity<>("Error: Usuario o DNI duplicado", HttpStatus.CONFLICT);
		}

		// Retorno 201 indicando que el recurso se ha creado correctamente
		return new ResponseEntity<>("Usuario creado con exito", HttpStatus.CREATED);
	}
}
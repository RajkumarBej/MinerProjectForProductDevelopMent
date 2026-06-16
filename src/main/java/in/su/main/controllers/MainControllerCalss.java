package in.su.main.controllers;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import in.su.main.servlets.UserServices;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
public class MainControllerCalss {
	
	@Autowired
	private UserServices services;
	
	@GetMapping("/ImageUploadPage")
	public String OpenImageUploadPage() {
		return "ImageMetadataExtractor";
	}
	
	@PostMapping("/imageUploaded")
	public String openMetadataExtrationResponsePage(HttpServletRequest req, Model model) {
		services.ImageMetadataExtraction(req, model);
		
		HttpSession session=req.getSession();
		session.setAttribute("uploadPath", model.getAttribute("uploadPath"));
		session.setAttribute("fileName", model.getAttribute("fileName"));
		session.setAttribute("metadata", model.getAttribute("metadata"));
		return "ImageMetadataExtractorResponsePage";
	}
	@GetMapping("/Find-last-loc")
	public void redirectToGoogleMap(HttpServletRequest req, HttpServletResponse res, Model model) throws IOException {
		HttpSession session=req.getSession();
		String s=(String) session.getAttribute("uploadPath");
		String s1=(String) session.getAttribute("fileName");
		
		services.findGPSCodinate(req, res, s, model);
		double latitude=(double) model.getAttribute("latitude");
		double longitude=(double) model.getAttribute("longitude");
		
		res.sendRedirect("https://www.google.com/maps?q="+latitude+","+longitude);
//		res.sendRedirect("https://www.google.com/maps?q="+"20°12'21.47\"N,85°41'46.64\"E");
	}
	@GetMapping("/Download-json")
	public String DownloadJSON(HttpServletRequest req,Model model) {
		HttpSession session=req.getSession();
		String uploadPath=(String) session.getAttribute("uploadPath");
		String fileName=(String) session.getAttribute("fileName"); 
		
		//adding session object in model boject to reflect the output in response page
		model.addAttribute("fileName",session.getAttribute("fileName"));
		model.addAttribute("metadata",session.getAttribute("metadata"));
		model.addAttribute("uploadPath",model.getAttribute("uploadPath"));
		
		services.generateJSON(uploadPath, fileName);
		return "ImageMetadataExtractorResponsePage";
	}
	@GetMapping("/img-test")
	public String imageTesting(HttpServletRequest req, Model model) throws Exception {
		HttpSession session=req.getSession();
		String uploadPath=(String) session.getAttribute("uploadPath");
		
		model.addAttribute("fileName",session.getAttribute("fileName"));
		model.addAttribute("metadata",session.getAttribute("metadata"));
		model.addAttribute("uploadPath",model.getAttribute("uploadPath"));
		
		boolean response= services.imageTesting(uploadPath);
		if(!response) model.addAttribute("message1","The Image is safe.");
		if(response) model.addAttribute("message2","The Image is not safe.");
		return "ImageMetadataExtractorResponsePage";
	}
}

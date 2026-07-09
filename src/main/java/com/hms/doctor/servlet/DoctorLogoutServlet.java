package com.hms.doctor.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/doctorLogout")
public class DoctorLogoutServlet extends HttpServlet{

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		
		HttpSession session = req.getSession(true);
		session.removeAttribute("doctorObj"); // Managed by Spring Session Redis
		session.setAttribute("successMsg", "Doctor Logout Successfully."); // Managed by Spring Session Redis
		resp.sendRedirect("doctor_login.jsp");
	}
	
	

}

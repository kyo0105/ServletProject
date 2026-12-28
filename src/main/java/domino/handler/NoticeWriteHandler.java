package domino.handler;

import java.io.PrintWriter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import domino.dto.EmpDTO;
import domino.dto.NoticeDTO;
import domino.service.NoticeWriteService;

public class NoticeWriteHandler implements CommandHandler {

	@Override
	public String process(HttpServletRequest request, HttpServletResponse response) throws Exception {

		HttpSession session = request.getSession();
		EmpDTO empDto = (EmpDTO) session.getAttribute("emp");
		
		if (empDto == null) return "404";	// 관리자만 접근 가능 (화면 진입·저장 공통)
		
		if (request.getMethod().equals("GET")) {
			
			return "notice/newsWrite";
			
		} else if (request.getMethod().equals("POST")) {
			
			String title = request.getParameter("title");
			String content = request.getParameter("content");
			String type = request.getParameter("type");
			String emp_id = empDto.getEmp_id();	// 작성자는 세션의 관리자 아이디로 지정

			NoticeDTO dto = new NoticeDTO();
			dto.setTitle(title);
			dto.setContent(content);
			dto.setType(type);
			dto.setEmp_id(emp_id);

			NoticeWriteService writeService = NoticeWriteService.getInstance();
			
			try {
				int rowCount = writeService.write(dto);
				
				if (rowCount == 1) {
					String location = "newsList.do?type=" + type;
					response.sendRedirect(location);
				} else {
					return "notice/newsWrite";
				}
				
			} catch (RuntimeException e) {
				response.setContentType("text/html; charset=UTF-8");
				PrintWriter writer = response.getWriter();
				writer.println("<script>alert('에러가 발생하였습니다. 같은 현상이 반복되면 관리자에게 문의바랍니다.'); history.back();</script>");
				writer.close();
			}
			
		}
		
		return null;
	}

}

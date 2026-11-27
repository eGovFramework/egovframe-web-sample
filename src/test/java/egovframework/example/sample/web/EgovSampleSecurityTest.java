package egovframework.example.sample.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import egovframework.example.config.EgovSecurityHeaderFilter;
import egovframework.example.sample.service.SampleVO;
import egovframework.test.EgovTestAbstractSpringMvc;

/**
 * [게시판] 보안 점검 조치 테스트 (보안 헤더, 서버 입력값 검증, 페이지 번호 보정, 에러 응답)
 */
class EgovSampleSecurityTest extends EgovTestAbstractSpringMvc {

	private static MockHttpServletRequestBuilder addSample(final String name, final String useYn,
			final String regUser) {
		return post("/addSample.do").param("name", name).param("description", "desc").param("useYn", useYn)
				.param("regUser", regUser);
	}

	private int listPageIndex(final String pageIndex) throws Exception {
		final MvcResult result = mockMvc.perform(post("/egovSampleList.do").param("pageIndex", pageIndex))
				.andExpect(status().isOk()).andReturn();
		return ((SampleVO) result.getModelAndView().getModel().get("sampleVO")).getPageIndex();
	}

	@Test
	void securityHeaders() throws Exception {
		final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/");
		final MockHttpServletResponse response = new MockHttpServletResponse();
		new EgovSecurityHeaderFilter().doFilter(request, response, new MockFilterChain());

		assertEquals("DENY", response.getHeader("X-Frame-Options"));
		assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
		assertEquals("strict-origin-when-cross-origin", response.getHeader("Referrer-Policy"));
		assertEquals(true, response.getHeader("Content-Security-Policy").contains("frame-ancestors 'none'"));
		assertEquals(null, response.getHeader("Strict-Transport-Security"), "HTTP 요청에는 HSTS 를 붙이지 않는다.");
	}

	@Test
	void securityHeadersHttps() throws Exception {
		final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/");
		request.setSecure(true);
		final MockHttpServletResponse response = new MockHttpServletResponse();
		new EgovSecurityHeaderFilter().doFilter(request, response, new MockFilterChain());

		assertEquals("max-age=31536000; includeSubDomains", response.getHeader("Strict-Transport-Security"));
	}

	@Test
	void pageIndexClamped() throws Exception {
		assertEquals(1, listPageIndex("0"));
		assertEquals(1, listPageIndex("-5"));
		final int lastPage = listPageIndex("2147483647");
		assertEquals(true, lastPage > 1, "범위를 넘는 페이지는 마지막 페이지로 보정한다. lastPage=" + lastPage);
	}

	@Test
	void pageIndexNotNumber() throws Exception {
		mockMvc.perform(post("/egovSampleList.do").param("pageIndex", "abc")).andExpect(status().isBadRequest());
	}

	@Test
	void searchConditionInvalid() throws Exception {
		mockMvc.perform(post("/egovSampleList.do").param("searchCondition", "abc").param("searchKeyword", "a"))
				.andExpect(status().isOk()).andExpect(view().name("sample/egovSampleList"));
	}

	@Test
	void invalidLocaleIgnored() throws Exception {
		mockMvc.perform(get("/").param("language", "../../")).andExpect(status().isOk());
	}

	@Test
	void nameTooLong() throws Exception {
		mockMvc.perform(addSample("n".repeat(51), "Y", "test")).andExpect(status().isOk())
				.andExpect(view().name("sample/egovSampleRegister"))
				.andExpect(model().attributeHasFieldErrors("sampleVO", "name"));
	}

	@Test
	void descriptionTooLong() throws Exception {
		mockMvc.perform(post("/addSample.do").param("name", "n").param("description", "d".repeat(201))
				.param("useYn", "Y").param("regUser", "test")).andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("sampleVO", "description"));
	}

	@Test
	void regUserTooLong() throws Exception {
		mockMvc.perform(addSample("n", "Y", "u".repeat(11))).andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("sampleVO", "regUser"));
	}

	@Test
	void useYnInvalid() throws Exception {
		mockMvc.perform(addSample("n", "ZZ", "test")).andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("sampleVO", "useYn"));
	}

	@Test
	void updateNotFound() throws Exception {
		mockMvc.perform(post("/updateSample.do").param("id", "SAMPLE-99999").param("name", "n")
				.param("description", "d").param("useYn", "Y").param("regUser", "test"))
				.andExpect(status().isInternalServerError()).andExpect(view().name("cmmn/egovError"));
	}

	@Test
	void deleteNotFound() throws Exception {
		mockMvc.perform(post("/deleteSample.do").param("id", "SAMPLE-99999"))
				.andExpect(status().isInternalServerError()).andExpect(view().name("cmmn/egovError"));
	}

	@Test
	void unknownUrl() throws Exception {
		mockMvc.perform(post("/nonexist.do")).andExpect(status().isNotFound());
		mockMvc.perform(get("/nonexist.do")).andExpect(status().isNotFound());
	}

	@Test
	void methodNotAllowedHasNoErrorView() throws Exception {
		mockMvc.perform(get("/deleteSample.do")).andExpect(status().isMethodNotAllowed())
				.andExpect(header().string("Allow", "POST"));
	}

}

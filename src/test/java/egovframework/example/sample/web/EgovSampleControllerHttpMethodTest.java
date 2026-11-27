package egovframework.example.sample.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import egovframework.example.sample.service.SampleVO;
import egovframework.test.EgovTestAbstractSpringMvc;

/**
 * [게시판] URL 메서드 정책 테스트
 *
 * <p>
 * "/" 만 GET 을 허용하고, 나머지 URL 은 POST 만 허용한다.
 * 등록·수정·삭제 후에는 쿼리스트링 없이 "/" 로 리다이렉트하고, 조회조건은 Flash Attribute 로 전달한다.
 * </p>
 */
class EgovSampleControllerHttpMethodTest extends EgovTestAbstractSpringMvc {

	private static final String[] POST_ONLY_URLS = { "/egovSampleList.do", "/addSampleView.do", "/addSample.do",
			"/updateSampleView.do", "/updateSample.do", "/deleteSample.do", };

	@Test
	void rootGet() throws Exception {
		mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("sample/egovSampleList"));
	}

	@Test
	void rootPost() throws Exception {
		mockMvc.perform(post("/")).andExpect(status().isMethodNotAllowed()).andExpect(header().string("Allow", "GET"));
	}

	@Test
	void rootIgnoresQueryString() throws Exception {
		final MvcResult result = mockMvc.perform(get("/").param("pageIndex", "3").param("searchKeyword", "xx"))
				.andExpect(status().isOk()).andReturn();
		final SampleVO sampleVO = (SampleVO) result.getModelAndView().getModel().get("sampleVO");
		assertEquals(1, sampleVO.getPageIndex(), "쿼리스트링의 pageIndex 는 무시해야 한다.");
		assertEquals("", sampleVO.getSearchKeyword(), "쿼리스트링의 searchKeyword 는 무시해야 한다.");
	}

	@Test
	void rootUsesFlashCondition() throws Exception {
		final SampleVO flashVO = new SampleVO();
		flashVO.setSearchCondition("1");
		flashVO.setSearchKeyword("Runtime");
		mockMvc.perform(get("/").flashAttr("sampleVO", flashVO)).andExpect(status().isOk())
				.andExpect(model().attribute("sampleVO", flashVO));
	}

	@Test
	void getNotAllowed() throws Exception {
		for (final String url : POST_ONLY_URLS) {
			mockMvc.perform(get(url)).andExpect(status().isMethodNotAllowed())
					.andExpect(header().string("Allow", "POST"));
		}
	}

	@Test
	void listPost() throws Exception {
		mockMvc.perform(post("/egovSampleList.do").param("pageIndex", "2")).andExpect(status().isOk())
				.andExpect(view().name("sample/egovSampleList"));
	}

	@Test
	void addRedirectsToRoot() throws Exception {
		final MvcResult result = mockMvc
				.perform(post("/addSample.do").param("name", "redirect test").param("description", "redirect test")
						.param("useYn", "Y").param("regUser", "test").param("searchCondition", "1")
						.param("searchKeyword", "redirect").param("pageIndex", "2").param("pageUnit", "20"))
				.andExpect(status().isFound()).andExpect(redirectedUrl("/"))
				.andExpect(flash().attributeExists("sampleVO")).andReturn();
		// 등록 후에는 새 글이 보이도록 검색조건·페이지를 초기화하고 페이징 단위만 유지한다.
		final SampleVO flashVO = (SampleVO) result.getFlashMap().get("sampleVO");
		assertEquals("", flashVO.getSearchKeyword());
		assertEquals(1, flashVO.getPageIndex());
		assertEquals(20, flashVO.getPageUnit().intValue());
	}

	@Test
	void updateRedirectsToRoot() throws Exception {
		final MvcResult result = mockMvc
				.perform(post("/updateSample.do").param("id", "SAMPLE-00001").param("name", "Runtime Environment")
						.param("description", "Foundation Layer").param("useYn", "Y").param("regUser", "admin")
						.param("pageIndex", "2"))
				.andExpect(status().isFound()).andExpect(redirectedUrl("/")).andReturn();
		assertEquals(2, ((SampleVO) result.getFlashMap().get("sampleVO")).getPageIndex());
	}

}

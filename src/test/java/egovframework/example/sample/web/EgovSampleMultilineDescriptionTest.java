package egovframework.example.sample.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import egovframework.example.sample.service.SampleVO;
import egovframework.test.EgovTestAbstractSpringMvc;

@Transactional
class EgovSampleMultilineDescriptionTest extends EgovTestAbstractSpringMvc {

	private static final String NAME = "여러 줄 설명 검증";

	@Test
	void registersTwoLinesAtLimit() throws Exception {
		String text = "가".repeat(99) + "\n" + "나".repeat(100);
		SampleVO saved = register(text);
		assertEquals(text, saved.getDescription());
	}

	@Test
	void preservesBlankLineAndRejectsOneExtraCharacter() throws Exception {
		String id = register("수정 전").getId();
		String text = "계획\n\n" + "안".repeat(196);
		update(id, text).andExpect(redirectedUrl("/"));
		assertEquals(text, readDescription(id));

		update(id, text + "끝").andExpect(model().attributeHasFieldErrors("sampleVO", "description"));
		assertEquals(text, readDescription(id));
	}

	private SampleVO register(String text) throws Exception {
		mockMvc.perform(post("/addSample.do").param("name", NAME).param("useYn", "Y").param("regUser", "eGov")
				.param("description", text.replace("\n", "\r\n"))).andExpect(redirectedUrl("/"));
		List<?> rows = (List<?>) mockMvc.perform(post("/egovSampleList.do").param("searchCondition", "1")
				.param("searchKeyword", NAME)).andReturn().getModelAndView().getModel().get("resultList");
		assertEquals(1, rows.size());
		return (SampleVO) rows.get(0);
	}

	private ResultActions update(String id, String text) throws Exception {
		return mockMvc.perform(post("/updateSample.do").param("id", id).param("name", NAME)
				.param("useYn", "Y").param("regUser", "eGov").param("description", text.replace("\n", "\r\n")));
	}

	private String readDescription(String id) throws Exception {
		SampleVO saved = (SampleVO) mockMvc.perform(post("/updateSampleView.do").param("id", id))
				.andReturn().getModelAndView().getModel().get("sampleVO");
		return saved.getDescription();
	}
}

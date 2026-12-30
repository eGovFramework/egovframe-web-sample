package egovframework.example.sample.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

import java.util.List;

import org.egovframe.rte.ptl.mvc.filter.HTMLTagFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import egovframework.example.sample.service.SampleVO;
import egovframework.test.EgovTestAbstractSpringMvc;

class EgovSampleDisplayTextTest extends EgovTestAbstractSpringMvc {

	@Test
	@Transactional
	void preservesAmpersandAndLiteralEntityOnListAndEdit(@Autowired WebApplicationContext context) throws Exception {
		MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(new HTMLTagFilter()).build();
		mvc.perform(post("/addSample.do").param("name", "문화 & 예술").param("description", "표기 예시: &amp;")
				.param("regUser", "A&B").param("useYn", "Y")).andExpect(redirectedUrl("/"));

		List<?> rows = (List<?>) mvc.perform(post("/egovSampleList.do").param("searchCondition", "1")
				.param("searchKeyword", "문화 & 예술")).andReturn().getModelAndView().getModel().get("resultList");
		assertEquals(1, rows.size());
		SampleVO row = (SampleVO) rows.get(0);
		assertDisplayText(row);

		SampleVO detail = (SampleVO) mvc.perform(post("/updateSampleView.do").param("id", row.getId()))
				.andReturn().getModelAndView().getModel().get("sampleVO");
		assertDisplayText(detail);
		mvc.perform(post("/updateSample.do").param("id", detail.getId()).param("name", detail.getName())
				.param("description", detail.getDescription()).param("regUser", detail.getRegUser()).param("useYn", "Y"))
				.andExpect(model().hasNoErrors()).andExpect(redirectedUrl("/"));
	}

	private static void assertDisplayText(SampleVO sample) {
		assertEquals("문화 & 예술", sample.getName());
		assertEquals("표기 예시: &amp;", sample.getDescription());
		assertEquals("A&B", sample.getRegUser());
	}
}

package egovframework.example.sample.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.egovframe.rte.fdl.property.impl.EgovPropertyServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.support.SimpleSessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import egovframework.example.sample.service.EgovSampleService;
import egovframework.example.sample.service.SampleVO;

/**
 * [게시판][EgovSampleController.addSample] 등록 후 목록 상태 왕복 테스트
 *
 * <p>
 * addSample.do, updateSample.do, deleteSample.do 는 모두 쿼리스트링 없이 "/" 로 리다이렉트하고
 * 목록 조회조건은 Flash Attribute(sampleVO) 로 돌려준다. 수정·삭제는 searchCondition,
 * searchKeyword, pageIndex 까지 유지하고, 등록은 새 글이 보이도록 페이징 단위(pageUnit, pageSize)만
 * 유지한다.
 * </p>
 */
class EgovSampleControllerAddSampleRedirectTest {

	/** 아무것도 하지 않는 EgovSampleService 대역 */
	private static final EgovSampleService STUB_SERVICE = new EgovSampleService() {

		@Override
		public int insertSample(final SampleVO vo) {
			// 등록 성공으로 간주한다.
			return 1;
		}

		@Override
		public int updateSample(final SampleVO vo) {
			// 수정 성공으로 간주한다.
			return 1;
		}

		@Override
		public int deleteSample(final SampleVO vo) {
			// 삭제 성공으로 간주한다.
			return 1;
		}

		@Override
		public SampleVO selectSample(final SampleVO vo) {
			return vo;
		}

		@Override
		public List<SampleVO> selectSampleList(final SampleVO vo) {
			return Collections.emptyList();
		}

		@Override
		public int selectSampleListTotCnt(final SampleVO vo) {
			return 0;
		}

	};

	private static EgovSampleController controller() {
		final Map<String, String> properties = new HashMap<>();
		properties.put("pageUnit", "10");
		properties.put("pageSize", "10");
		final EgovPropertyServiceImpl propertiesService = new EgovPropertyServiceImpl();
		propertiesService.setProperties(properties);
		return new EgovSampleController(STUB_SERVICE, propertiesService);
	}

	private static SampleVO sampleVO() {
		final SampleVO sampleVO = new SampleVO();
		sampleVO.setId("SAMPLE-00011");
		sampleVO.setName("test");
		sampleVO.setDescription("test");
		sampleVO.setUseYn("Y");
		sampleVO.setRegUser("test");
		sampleVO.setSearchCondition("0");
		sampleVO.setSearchKeyword("0011");
		sampleVO.setPageIndex(3);
		sampleVO.setPageUnit(20);
		sampleVO.setPageSize(5);
		return sampleVO;
	}

	@Test
	void test() {
		// given
		final EgovSampleController controller = controller();

		final SampleVO updateVO = sampleVO();
		final RedirectAttributesModelMap updateAttributes = new RedirectAttributesModelMap();

		final SampleVO addVO = sampleVO();
		final RedirectAttributesModelMap addAttributes = new RedirectAttributesModelMap();

		// when
		final String updateView = controller.updateSample(updateVO,
				new BeanPropertyBindingResult(updateVO, "sampleVO"), new ExtendedModelMap(), updateAttributes,
				new SimpleSessionStatus());

		final String addView = controller.addSample(addVO, new BeanPropertyBindingResult(addVO, "sampleVO"),
				new ExtendedModelMap(), addAttributes, new SimpleSessionStatus());

		// then
		assertEquals(updateView, addView, "등록도 수정과 같은 목록 화면으로 돌아가야 한다.");

		assertEquals("redirect:/", addView, "등록 후 쿼리스트링 없이 \"/\" 로 돌아가야 한다.");

		final SampleVO updateFlash = (SampleVO) updateAttributes.getFlashAttributes().get("sampleVO");
		assertEquals("0", updateFlash.getSearchCondition(), "수정 후 검색조건을 유지해야 한다.");
		assertEquals("0011", updateFlash.getSearchKeyword(), "수정 후 검색어를 유지해야 한다.");
		assertEquals(3, updateFlash.getPageIndex(), "수정 후 현재 페이지를 유지해야 한다.");

		final SampleVO addFlash = (SampleVO) addAttributes.getFlashAttributes().get("sampleVO");
		assertEquals(20, addFlash.getPageUnit().intValue(), "등록 후 페이징 단위를 유지해야 한다.");
		assertEquals(5, addFlash.getPageSize().intValue(), "등록 후 페이지 번호 개수를 유지해야 한다.");
		assertEquals(1, addFlash.getPageIndex(), "등록 후 새 글이 보이도록 첫 페이지로 돌아가야 한다.");
		assertEquals("", addFlash.getSearchKeyword(), "등록 후 검색어는 초기화해야 한다.");
	}

}

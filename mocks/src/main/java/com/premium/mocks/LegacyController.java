package com.premium.mocks;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/legacy")
public class LegacyController {

	private static final Pattern NUMBER = Pattern.compile("<PolicyNumber>\\s*(.*?)\\s*</PolicyNumber>");

	private final Chaos chaos;
	private final PolicyController policies;

	public LegacyController(Chaos chaos, PolicyController policies) {
		this.chaos = chaos;
		this.policies = policies;
	}

	@PostMapping(value = "/policy-lookup", consumes = { "application/xml", "text/xml" }, produces = "application/xml")
	public String lookup(@RequestBody String xml) {
		chaos.apply("policy");
		Matcher m = NUMBER.matcher(xml);
		Map<String, Object> p = m.find() ? policies.find(m.group(1)) : null;
		if (p == null) {
			// Legacy style: HTTP 200 with the error inside the body
			return "<Error><Code>E404</Code><Text>Policy not found</Text></Error>";
		}
		return "<PolicyResponse>" + "<PolicyNumber>" + p.get("policyNumber") + "</PolicyNumber>" + "<HolderName>"
				+ p.get("holderName") + "</HolderName>" + "<Status>" + p.get("status") + "</Status>" + "<ExpiryDate>"
				+ p.get("expiryDate") + "</ExpiryDate>" + "<PremiumAmount>" + p.get("premiumAmount")
				+ "</PremiumAmount>" + "</PolicyResponse>";
	}
}
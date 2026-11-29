package soa.lab.labwork_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.xml.Jaxb2RootElementHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.PropertyException;

@Configuration
public class XmlConfig implements WebMvcConfigurer {

	@Override
	public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
		builder.withXmlConverter(new Jaxb2RootElementHttpMessageConverter() {
			@Override
			protected void customizeMarshaller(Marshaller marshaller) {
				try {
					marshaller.setProperty(Marshaller.JAXB_FRAGMENT, true);
					marshaller.setProperty("org.glassfish.jaxb.xmlHeaders",
							"<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
				}
				catch (PropertyException e) {
					throw new HttpMessageConversionException("Cannot configure JAXB", e);
				}
			}
		});
	}

}

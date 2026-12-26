package org.medicarnet.msrendezvous.events;

import org.medicarnet.msrendezvous.service.RappelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Component
public class VaccinListener {
    private static final Logger log = LoggerFactory.getLogger(VaccinListener.class);

    private final RappelService rappels;
    private final JsonMapper json;

    public VaccinListener(RappelService rappels, JsonMapper json) {
        this.rappels = rappels;
        this.json = json;
    }

    @KafkaListener(topics = "${medicarnet.kafka.topic.vaccin-effectue:vaccin-effectue}",
            groupId = "ms-rendezvous",
            properties = {
                    "auto.offset.reset=earliest",
                    "key.deserializer=org.apache.kafka.common.serialization.StringDeserializer",
                    "value.deserializer=org.apache.kafka.common.serialization.StringDeserializer"
            })
    public void recevoir(String message) {
        try {
            rappels.programmer(json.readValue(message, VaccinEffectue.class));
        } catch (JacksonException e) {
            log.error("Message illisible ignore : {}", message);
        }
    }
}

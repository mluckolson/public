/**
 *  ESPHome Everything Presence Pro (Hubitat driver)
 *
 *  Version 0.9.2
 *    0.9.2 - Performance: much lower hub load per message (espHomeApiEverythingPresence library)
 *    0.9.1 - First public release (published as 1.1)
 *            Includes: saved timeout preferences no longer overwritten by the device's old values;
 *            entity list fetched when missing (e.g. after switching drivers)
 *
 *  Connects an Everything Presence Pro to Hubitat over the ESPHome native API.
 *  No Home Assistant required.
 *
 *  Requires the espHomeApiEverythingPresence library (namespace mluckolson), installed first.
 *
 *  Entity names follow the official firmware:
 *  https://github.com/EverythingSmartHome/everything-presence-pro
 *
 *  Limitation: the library does not support ESPHome API encryption, so the device's
 *  "api:" block must have no encryption key.
 *
 *  MIT License
 *  Copyright 2026 mluckolson
 *  Portions Copyright 2022 Jonathan Bradshaw (jb@nrgup.net), from whose EverythingPresenceOne
 *  driver the structure of this driver is derived.
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in all
 *  copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NON-INFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *  SOFTWARE.
 */
import groovy.transform.Field
import java.util.concurrent.ConcurrentHashMap

// SLIM: entity tables live in memory, not in state, so they are not saved on every message
@Field static final Map ENTITY_CACHE = new ConcurrentHashMap<>()

// ESPHome entity name -> Hubitat attribute (binary sensors; value 'active'/'inactive')
@Field static final Map BINARY_ENTITIES = [
    'Occupancy'       : 'motion',          // combined mmWave + static + PIR, with off-delay
    'Motion'          : 'pir',
    'mmWave Presence' : 'mmwave',
    'Static Presence' : 'staticPresence',
    'Tracking Presence': 'trackingPresence',
    'Zone 1 Presence' : 'zone1',
    'Zone 2 Presence' : 'zone2',
    'Zone 3 Presence' : 'zone3',
    'Zone 4 Presence' : 'zone4',
    'Entry 1 Presence': 'entry1',
    'Entry 2 Presence': 'entry2'
]

// ESPHome entity name -> Hubitat attribute (target counts)
@Field static final Map COUNT_ENTITIES = [
    'Zone 1 Target Count': 'zone1Targets',
    'Zone 2 Target Count': 'zone2Targets',
    'Zone 3 Target Count': 'zone3Targets',
    'Zone 4 Target Count': 'zone4Targets'
]

// preference name -> ESPHome number entity name
@Field static final Map NUMBER_PREFS = [
    'occupancyTimeout': 'Occupancy Timeout',
    'motionTimeout'   : 'Motion Timeout'
]

metadata {
    definition(
        name: 'ESPHome Everything Presence Pro',
        namespace: 'mluckolson',
        author: 'mluckolson',
        importUrl: 'https://raw.githubusercontent.com/mluckolson/public/main/hubitat/EverythingPresencePro/ESPHome-EverythingPresencePro.groovy',
        singleThreaded: true) {

        capability 'Configuration'
        capability 'Initialize'
        capability 'Refresh'
        capability 'Sensor'
        capability 'MotionSensor'
        capability 'IlluminanceMeasurement'
        capability 'RelativeHumidityMeasurement'
        capability 'TemperatureMeasurement'
        capability 'CarbonDioxideMeasurement'   // only reports on CO2 firmware variants
        capability 'Switch'                     // controls the "Relay Output"

        attribute 'pir', 'enum', ['active', 'inactive']
        attribute 'mmwave', 'enum', ['active', 'inactive']
        attribute 'staticPresence', 'enum', ['active', 'inactive']
        attribute 'trackingPresence', 'enum', ['active', 'inactive']
        attribute 'zone1', 'enum', ['active', 'inactive']
        attribute 'zone2', 'enum', ['active', 'inactive']
        attribute 'zone3', 'enum', ['active', 'inactive']
        attribute 'zone4', 'enum', ['active', 'inactive']
        attribute 'entry1', 'enum', ['active', 'inactive']
        attribute 'entry2', 'enum', ['active', 'inactive']
        attribute 'zone1Targets', 'number'
        attribute 'zone2Targets', 'number'
        attribute 'zone3Targets', 'number'
        attribute 'zone4Targets', 'number'

        // populated by the ESPHome API library
        attribute 'networkStatus', 'enum', ['connecting', 'online', 'offline']

        command 'restart'
        command 'setNumber', [[name: 'Entity name*', type: 'STRING', description: 'Exact ESPHome entity name, e.g. Static Presence Timeout'],
                              [name: 'Value*', type: 'NUMBER']]
        command 'setSwitch', [[name: 'Entity name*', type: 'STRING', description: 'Exact ESPHome entity name, e.g. Static Presence Sensor Enable'],
                              [name: 'State*', type: 'ENUM', constraints: ['on', 'off']]]
        command 'setSelect', [[name: 'Entity name*', type: 'STRING', description: 'Exact ESPHome entity name, e.g. LED Mode'],
                              [name: 'Option*', type: 'STRING']]
        command 'listEntities'
    }

    preferences {
        input name: 'ipAddress',    // required by API library
            type: 'text',
            title: '<b>Device IP Address</b>',
            required: true

        input name: 'password',     // optional, used by API library
            type: 'text',
            title: '<b>Device Password</b>',
            description: '<i>(if required)</i>',
            required: false

        input name: 'occupancyTimeout',
            type: 'number',
            title: '<b>Occupancy Timeout (seconds)</b>',
            description: '<i>Delay before Occupancy (motion) goes inactive. Leave blank to not change.</i>',
            required: false

        input name: 'motionTimeout',
            type: 'number',
            title: '<b>PIR Motion Timeout (seconds)</b>',
            description: '<i>Delay before the PIR "pir" attribute goes inactive. Leave blank to not change.</i>',
            required: false

        input name: 'txtEnable', type: 'bool', title: '<b>Enable descriptionText logging</b>', defaultValue: true

        input name: 'logEnable', type: 'bool', title: '<b>Enable debug logging</b>', defaultValue: false,
            description: '<i>Turns on debug logging for 30 minutes.</i>'
    }
}

// ---------------------------------------------------------------------------
// Lifecycle
// ---------------------------------------------------------------------------

void installed() {
    log.info "${device} driver installed"
}

void initialize() {
    // Without the entity list every report is ignored, and the library only fetches it again
    // for a new device or firmware unless asked (it can be missing after switching drivers)
    // the entity list is kept in memory only, so always fetch it on initialize
    clearCache()
    state.requireRefresh = true
    // API library opens the socket and reconnects automatically
    openSocket()
    if (logEnable) { runIn(1800, 'logsOff') }
}

void updated() {
    log.info "${device} driver configuration updated"
    // Sent from handleState when the device next reports each setting. Until then its
    // old value must not overwrite what was just saved.
    state.pendingNumbers = enteredNumbers()
    initialize()
}

void uninstalled() {
    closeSocket('driver uninstalled')
    log.info "${device} driver uninstalled"
}

void logsOff() {
    espHomeSubscribeLogs(0, false)   // 0 = none
    device.updateSetting('logEnable', [value: 'false', type: 'bool'])
    log.info "${device} debug logging disabled"
}

void refresh() {
    log.info "${device} refresh"
    state.clear()
    clearCache()
    state.requireRefresh = true
    espHomeDeviceInfoRequest()
}

// Push timeout preferences to the device
void configure() {
    enteredNumbers().each { prefName, value ->
        setNumber(NUMBER_PREFS[prefName as String], value)
    }
}

// ---------------------------------------------------------------------------
// Commands
// ---------------------------------------------------------------------------

void on() { setSwitch('Relay Output', 'on') }

void off() { setSwitch('Relay Output', 'off') }

void restart() {
    final Long key = entityKey('Restart Device')
    if (key == null) { return }
    log.info "${device} restart"
    espHomeButtonCommand([key: key])
}

void setNumber(final String entityName, final Object value) {
    sendNumber(entityName, value)
}

// Returns false if nothing was sent
private boolean sendNumber(final String entityName, final Object value) {
    final Long key = entityKey(entityName)
    if (key == null) { return false }
    final BigDecimal number = value as BigDecimal
    final Map limits = cache().limits.get(entityName) as Map
    if (limits && (number < (limits.min as BigDecimal) || number > (limits.max as BigDecimal))) {
        log.warn "${entityName} must be between ${limits.min} and ${limits.max}"
        return false
    }
    log.info "Setting ${entityName} to ${number}"
    espHomeNumberCommand([key: key, state: number])
    return true
}

void setSwitch(final String entityName, final String newState) {
    final Long key = entityKey(entityName)
    if (key == null) { return }
    log.info "Setting ${entityName} to ${newState}"
    espHomeSwitchCommand([key: key, state: newState == 'on'])
}

void setSelect(final String entityName, final String option) {
    final Long key = entityKey(entityName)
    if (key == null) { return }
    log.info "Setting ${entityName} to ${option}"
    espHomeSelectCommand([key: key, state: option])
}

// Logs every entity name the device reported (use to find exact names for the set* commands)
void listEntities() {
    final Map names = cache().entities
    log.info "${device} entities (${names.size()}): ${names.collect { k, v -> "${k} [${v.p}]" }.sort().join(', ')}"
}

// ---------------------------------------------------------------------------
// ESPHome message handling (invoked by the API library)
// ---------------------------------------------------------------------------

void parse(final Map message) {
    if (logEnable) { log.debug "ESPHome received: ${message}" }

    switch (message.type) {
        case 'device':
            break
        case 'entity':
            handleEntity(message)
            break
        case 'state':
            handleState(message)
            break
    }
}

private void handleEntity(final Map message) {
    if (message.key == null || !message.name) { return }
    final Map tables = cache()

    final String name = message.name as String
    final Long key = message.key as Long
    tables.entities[name] = [k: key, p: message.platform]
    tables.keys[key.toString()] = name

    final boolean used = BINARY_ENTITIES.containsKey(name) || COUNT_ENTITIES.containsKey(name) ||
        NUMBER_PREFS.containsValue(name) || name == 'Temperature' || name == 'Humidity' || name == 'Illuminance' || name == 'CO2' ||
        name == 'Relay Output'
    if (!used) {
        Map ignore = (Map) espIgnoreKeys.get(device.id)
        if (ignore == null) { ignore = new ConcurrentHashMap(); espIgnoreKeys.put(device.id, ignore) }
        ignore.put(key, true)
    }

    if (message.platform == 'number' && message.minValue != null && message.maxValue != null) {
        tables.limits[name] = [min: message.minValue, max: message.maxValue]
    }
}

private void handleState(final Map message) {
    if (message.key == null) { return }
    final Map tables = cache()
    if (tables.keys.isEmpty()) {
        // memory was cleared (code saved) while connected: fetch the list again, once
        if (!tables.requested) { tables.requested = true; espHomeListEntitiesRequest() }
        return
    }
    if (message.hasState == false) { return }

    final String name = tables.keys[(message.key as Long).toString()]
    if (name == null) { return }

    // Binary sensors
    if (message.platform == 'binary' && BINARY_ENTITIES.containsKey(name)) {
        updateAttribute(BINARY_ENTITIES[name], message.state ? 'active' : 'inactive')
        return
    }

    // Relay output
    if (name == 'Relay Output' && message.platform == 'switch') {
        updateAttribute('switch', message.state ? 'on' : 'off')
        return
    }

    // Numeric sensors
    if (message.platform == 'sensor') {
        switch (name) {
            case 'Temperature':
                updateAttribute('temperature', convertTemperatureIfNeeded(message.state as BigDecimal, 'C', 1), "°${location.temperatureScale}")
                break
            case 'Humidity':
                updateAttribute('humidity', (message.state as BigDecimal).setScale(1, BigDecimal.ROUND_HALF_UP), '%rh')
                break
            case 'Illuminance':
                updateAttribute('illuminance', (message.state as BigDecimal).intValue(), 'lx')
                break
            case 'CO2':
                updateAttribute('carbonDioxide', (message.state as BigDecimal).intValue(), 'ppm')
                break
            default:
                if (COUNT_ENTITIES.containsKey(name)) {
                    updateAttribute(COUNT_ENTITIES[name], (message.state as BigDecimal).intValue())
                }
        }
        return
    }

    if (message.platform == 'number') {
        final String prefName = NUMBER_PREFS.find { it.value == name }?.key
        if (prefName) { handleNumberSetting(prefName, name, message.state as BigDecimal) }
    }
}

private void handleNumberSetting(final String prefName, final String entityName, final BigDecimal deviceValue) {
    final Map pending = state.pendingNumbers as Map
    if (pending?.containsKey(prefName)) {
        final Object wanted = pending[prefName]
        state.pendingNumbers = pending.findAll { it.key != prefName }
        // keep the saved preference; the device reports the new value after accepting it
        if (sendNumber(entityName, wanted)) { return }
    }
    // Mirror device-side numbers back into the matching preference
    device.updateSetting(prefName, [value: deviceValue.intValue(), type: 'number'])
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

// Timeout preferences that are filled in (preference name -> value)
private Map enteredNumbers() {
    final Map values = [:]
    for (String prefName in NUMBER_PREFS.keySet()) {
        final Object raw = settings[prefName]
        if (raw != null && !raw.toString().trim().isEmpty()) { values[prefName] = raw as BigDecimal }
    }
    return values
}

private Map cache() {
    Map tables = (Map) ENTITY_CACHE.get(device.id)
    if (tables == null) {
        tables = [entities: new ConcurrentHashMap(), keys: new ConcurrentHashMap(), limits: new ConcurrentHashMap()]
        ENTITY_CACHE.put(device.id, tables)
    }
    return tables
}

private void clearCache() {
    ENTITY_CACHE.remove(device.id)
    espIgnoreKeys.remove(device.id)
    state.remove('entities')
    state.remove('keys')
    state.remove('limits')
}

private Long entityKey(final String entityName) {
    final Map entity = cache().entities.get(entityName) as Map
    if (entity == null) {
        log.warn "Entity '${entityName}' not found on device (run listEntities, or Refresh if entities are empty)"
        return null
    }
    return entity.k as Long
}

private void updateAttribute(final String attribute, final Object value, final String unit = null) {
    if (device.currentValue(attribute)?.toString() == value?.toString()) { return }
    final String descriptionText = "${attribute} was set to ${value}${unit ?: ''}"
    if (txtEnable) { log.info descriptionText }
    sendEvent(name: attribute, value: value, unit: unit, descriptionText: descriptionText)
}

// Must be last: includes the ESPHome API library helper
#include mluckolson.espHomeApiEverythingPresence

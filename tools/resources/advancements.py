"""The advancements tab of the mod."""
from blocks import *
from worldgen import BIOMES, DIMENSION


def location(**predicate):
    return {'trigger': 'minecraft:location', 'conditions': {'player': [{'condition': 'minecraft:entity_properties', 'entity': 'this',
                                                                       'predicate': {'location': predicate}}]}}


def has(*items):
    return {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': items[0] if len(items) == 1 else list(items)}]}}


def advancement(path, parent, icon, criteria, english, ukrainian, frame='task', experience=0, requirements=None, **display):
    key = f'advancements.{MOD}.{path}'
    content = {'display': {'icon': {'id': rl(icon)}, 'title': {'translate': f'{key}.title'}, 'description': {'translate': f'{key}.description'},
                           'frame': frame, **display}, 'criteria': criteria}
    if parent:
        content['parent'] = rl(parent)
    if requirements:
        content['requirements'] = requirements
    if experience:
        content['rewards'] = {'experience': experience}
    data(f'advancement/{path}', content)
    for part, index in (('title', 0), ('description', 1)):
        name(f'{key}.{part}', english[index], ukrainian[index])


def generate():
    there = rl(DIMENSION)
    advancement('root', None, 'furry_world:owonite_block', {
        'portal': {'trigger': rl('open_portal')}, 'arrived': {'trigger': 'minecraft:changed_dimension', 'conditions': {'to': there}}},
        ('Furry Dimension', 'Build a frame of Owonite blocks and touch it with UwUnite'),
        ('Furry Dimension', 'Збудуйте рамку з блоків ОвОніту й торкніться її УвУнітом'),
        requirements=[['portal', 'arrived']], background=rl('textures/block/owo_planks.png'), show_toast=False, announce_to_chat=False)
    advancement('enter', 'root', 'owo_leaves', {'arrived': {'trigger': 'minecraft:changed_dimension', 'conditions': {'to': there}}},
                ("What's This?", 'Step through the portal'), ('Що це таке?', 'Пройдіть крізь портал'))
    advancement('visit_biomes', 'enter', 'uwu_sapling', {kind: location(biomes=rl(biome)) for kind, biome in BIOMES.items()},
                ('Mood Swings', 'Visit the OwO, UwU and ToT biomes'), ('Перепади настрою', 'Побувайте в біомах OwO, UwU і ToT'), 'goal', 50)
    advancement('find_settlement', 'enter', 'owo_door', {'visited': location(structures='#' + rl('settlements'))},
                ('Same Paws, Different Sky', 'Find a settlement in the furry dimension'), ('Ті самі лапи, інше небо', 'Знайдіть поселення у вимірі фурі'))
    advancement('get_marshmallow', 'enter', 'fiery_marshmallow', {'has': has(rl('fiery_marshmallow'))},
                ('Do Not Eat', 'Mine a fiery marshmallow'), ('Не їсти', 'Здобудьте горючий маршмеллоу'))
    advancement('craft_torch', 'get_marshmallow', 'marshmallow_torch', {'has': has(rl('marshmallow_torch'))},
                ('He Is Fine', 'Put a marshmallow on a stick. He is only surprised'), ('З ним усе гаразд', 'Насадіть маршмеллоу на паличку. Він просто здивований'))
    advancement('enter_den', 'enter', 'minecraft:bone', {'visited': location(structures='#' + rl('wolf_dens'))},
                ('Into the Wolves\' Mouth', 'Find a den of barbarian wolves'), ('Вовкам у пащу', 'Знайдіть лігво вовків-варварів'))
    advancement('kill_chieftain', 'enter_den', 'chieftain_horn', {'killed': {'trigger': 'minecraft:player_killed_entity', 'conditions': {'entity': [
        {'condition': 'minecraft:entity_properties', 'entity': 'this', 'predicate': {'type': rl('barbarian_chieftain')}}]}}},
                ('Who Is the Good Boy Now?', 'Defeat the chieftain of the barbarians'), ('І хто тепер хороший хлопчик?', 'Здолайте ватажка варварів'), 'challenge', 100)
    advancement('open_temple', 'enter', 'mood_statue', {'opened': {'trigger': rl('open_temple')}},
                ('Emotional Intelligence', 'Give every statue in a temple of tears the face it wants'),
                ('Емоційний інтелект', 'Подаруйте кожній статуї в храмі сліз обличчя, якого вона хоче'), 'goal', 50)
    advancement('get_tear', 'open_temple', 'comforting_tear', {'has': has(rl('comforting_tear'))},
                ('A Good Cry', 'Find a Comforting Tear'), ('Виплакатися', 'Знайдіть Сльозу полегшення'), 'goal', 50)
    advancement('free_captive', 'find_settlement', 'minecraft:lead', {'freed': {'trigger': rl('free_captive')}},
                ('Paws Off', 'Drive the wolves out of a captured settlement and untie a resident'),
                ('Лапи геть', 'Проженіть вовків із захопленого поселення й розвʼяжіть жителя'), 'goal', 50)

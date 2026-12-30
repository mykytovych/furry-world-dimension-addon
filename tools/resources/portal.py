"""The portal and the frame that the game builds."""
from blocks import *


def generate():
    cube('dormant_owonite_block', loot=False)
    tag('block', 'minecraft:mineable/pickaxe', 'dormant_owonite_block')
    for suffix, start, end, faces in (('ns', [0, 0, 6], [16, 16, 10], ('north', 'south')), ('ew', [6, 0, 0], [10, 16, 16], ('east', 'west'))):
        asset(f'models/block/furry_portal_{suffix}', {
            'ambientocclusion': False, 'render_type': 'minecraft:translucent',
            'textures': {'particle': rl('block/furry_portal'), 'portal': rl('block/furry_portal')},
            'elements': [{'from': start, 'to': end, 'faces': {face: {'uv': [0, 0, 16, 16], 'texture': '#portal'} for face in faces}}]})
    variants('furry_portal', {'axis=x': turned('furry_portal_ns'), 'axis=z': turned('furry_portal_ew')})
    tag('block', 'minecraft:portals', 'furry_portal')
    name(f'block.{MOD}.furry_portal', 'Furry Portal', 'Портал фурі')
    name(f'block.{MOD}.dormant_owonite_block', 'Dormant Owonite Block', 'Блок сплячого ОвОніту')

from pathlib import Path
from docx import Document
from docx.shared import Pt, Inches, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.oxml.ns import qn
import re

ROOT = Path(r'D:/soft/workspace/IDEA/MES')
DOCS = ROOT / 'docs'
DOCS.mkdir(exist_ok=True)
OUT = DOCS / 'mes_source_explain_tmp.docx'

FONT_CN = 'Microsoft YaHei'
FONT_MONO = 'Consolas'

INCLUDE_EXT = {'.java', '.vue', '.js', '.css', '.sql', '.yaml', '.properties', '.xml', '.json', '.bat', '.ps1'}
INCLUDE_NAMES = {'pom.xml', 'package.json', '启动项目.bat', 'START_ALL.bat', 'OPEN_FRONTEND.ps1'}
EXCLUDE_PARTS = {'target', 'node_modules', 'dist', 'docs', '.git', '.idea'}
EXCLUDE_NAMES = {'package-lock.json'}

MODULE_ORDER = [
    '项目启动与构建文件',
    '后端入口、公共返回和异常处理',
    '后端配置模块',
    '登录认证与权限控制模块',
    '后端实体和数据传输对象',
    '后端 Controller 接口层',
    '后端 Service 业务层',
    '后端 Mapper 数据访问层',
    '后端工具类',
    '数据库脚本',
    '前端构建和入口',
    '前端请求和状态管理',
    '前端路由、布局和通用组件',
    '前端业务页面',
    '测试文件',
    '其他核心文件',
]

BUSINESS_TERMS = {
    'Employee': '员工账号，用于登录和区分管理员、操作工、质检员、仓管员。',
    'Equipment': '设备资料，用于记录生产现场设备和状态。',
    'Material': '物料资料，用于记录吸尘器生产所需物料和库存。',
    'Process': '工序资料，用于描述吸尘器生产步骤。',
    'WorkOrder': '生产工单，是生产任务的源头。',
    'Produce': '生产报工，记录产品 SN 从开始到结束的生产过程。',
    'Quality': '质量检查，判断产品是否合格。',
    'Storage': '成品入库，只有质检合格产品才能进入库存。',
    'Dashboard': '数据看板，用于汇总工单、产量、质检、库存等数据。',
    'Auth': '登录认证，确认用户身份并发放 token。',
}


def set_font(run, name=FONT_CN, size=None, bold=None, color=None):
    run.font.name = name
    run._element.rPr.rFonts.set(qn('w:ascii'), name)
    run._element.rPr.rFonts.set(qn('w:hAnsi'), name)
    run._element.rPr.rFonts.set(qn('w:eastAsia'), name)
    if size:
        run.font.size = Pt(size)
    if bold is not None:
        run.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)


def add_para(doc, text='', style=None, size=None, bold=None, color=None):
    p = doc.add_paragraph(style=style)
    r = p.add_run(text)
    set_font(r, size=size, bold=bold, color=color)
    return p


def add_bullet(doc, text):
    p = doc.add_paragraph(style='List Bullet')
    r = p.add_run(text)
    set_font(r)


def add_number(doc, text):
    p = doc.add_paragraph(style='List Number')
    r = p.add_run(text)
    set_font(r)


def add_code_line(doc, line):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Inches(0.22)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    r = p.add_run(line if line else ' ')
    set_font(r, FONT_MONO, size=8.5, color=(45, 45, 45))


def add_code_explain_line(doc, explanation):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Inches(0.38)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(3)
    r = p.add_run('\u89e3\u91ca\uff1a' + explanation)
    set_font(r, FONT_CN, size=8.8, color=(85, 85, 85))


def add_code_block(doc, code):
    for i, line in enumerate(code.splitlines(), start=1):
        add_code_line(doc, f'{i:04d}  {line}')


def add_code_with_inline_explanations(doc, code, ext):
    lines = code.splitlines()
    if not lines:
        add_code_line(doc, '0001  ')
        add_code_explain_line(doc, '\u8fd9\u4e00\u884c\u4e3a\u7a7a\uff0c\u8868\u793a\u8be5\u6587\u4ef6\u5f53\u524d\u6ca1\u6709\u5b9e\u9645\u4ee3\u7801\u5185\u5bb9\u3002')
        return
    for i, line in enumerate(lines, start=1):
        add_code_line(doc, f'{i:04d}  {line}')
        add_code_explain_line(doc, simple_line_explain(line, ext))


def add_table(doc, rows):
    table = doc.add_table(rows=len(rows), cols=len(rows[0]))
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = 'Table Grid'
    for i, row in enumerate(rows):
        for j, val in enumerate(row):
            cell = table.cell(i, j)
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            cell.text = ''
            p = cell.paragraphs[0]
            r = p.add_run(str(val))
            set_font(r, bold=(i == 0), size=9.5)
    doc.add_paragraph()


def setup_doc(doc):
    sec = doc.sections[0]
    sec.top_margin = Inches(0.65)
    sec.bottom_margin = Inches(0.65)
    sec.left_margin = Inches(0.7)
    sec.right_margin = Inches(0.7)
    normal = doc.styles['Normal']
    normal.font.name = FONT_CN
    normal._element.rPr.rFonts.set(qn('w:eastAsia'), FONT_CN)
    normal.font.size = Pt(10)
    for name, size in [('Heading 1', 18), ('Heading 2', 15), ('Heading 3', 12)]:
        st = doc.styles[name]
        st.font.name = FONT_CN
        st._element.rPr.rFonts.set(qn('w:eastAsia'), FONT_CN)
        st.font.size = Pt(size)
        st.font.bold = True


def should_include(path):
    rel_parts = set(path.relative_to(ROOT).parts)
    if EXCLUDE_PARTS & rel_parts:
        return False
    if path.name in EXCLUDE_NAMES:
        return False
    if path.name in INCLUDE_NAMES:
        return True
    return path.suffix in INCLUDE_EXT


def collect_files():
    files = []
    for path in ROOT.rglob('*'):
        if path.is_file() and should_include(path):
            rel = path.relative_to(ROOT).as_posix()
            files.append(rel)
    return sorted(set(files), key=lambda p: (module_index(module_for(p)), p))


def module_index(module):
    try:
        return MODULE_ORDER.index(module)
    except ValueError:
        return len(MODULE_ORDER)


def module_for(rel):
    if rel in ['pom.xml', '启动项目.bat', 'START_ALL.bat', 'OPEN_FRONTEND.ps1']:
        return '项目启动与构建文件'
    if rel.startswith('src/main/resources/sql/'):
        return '数据库脚本'
    if rel.startswith('src/test/'):
        return '测试文件'
    if rel.endswith('application.yaml') or rel.endswith('application.properties'):
        return '后端配置模块'
    if rel.startswith('src/main/java/'):
        if '/common/' in rel or rel.endswith('MesApplication.java') or '/exception/' in rel:
            return '后端入口、公共返回和异常处理'
        if '/config/' in rel:
            return '后端配置模块'
        if '/security/' in rel or '/controller/AuthController.java' in rel or '/service/AuthService' in rel or '/service/impl/AuthServiceImpl.java' in rel:
            return '登录认证与权限控制模块'
        if '/entity/' in rel or '/dto/' in rel:
            return '后端实体和数据传输对象'
        if '/controller/' in rel:
            return '后端 Controller 接口层'
        if '/service/' in rel:
            return '后端 Service 业务层'
        if '/mapper/' in rel:
            return '后端 Mapper 数据访问层'
        if '/util/' in rel:
            return '后端工具类'
    if rel in ['frontend/package.json', 'frontend/vite.config.js', 'frontend/src/main.js', 'frontend/src/App.vue']:
        return '前端构建和入口'
    if rel.startswith('frontend/src/api/') or rel.startswith('frontend/src/store/') or rel.startswith('frontend/src/utils/'):
        return '前端请求和状态管理'
    if rel.startswith('frontend/src/router/') or rel.startswith('frontend/src/layout/') or rel.startswith('frontend/src/components/') or rel.startswith('frontend/src/styles/'):
        return '前端路由、布局和通用组件'
    if rel.startswith('frontend/src/views/'):
        return '前端业务页面'
    return '其他核心文件'


def role_for(rel):
    name = Path(rel).name
    path = rel.replace('\\', '/')
    if name == 'pom.xml':
        return '后端构建配置，声明项目需要哪些 Java 依赖，以及如何启动 Spring Boot。'
    if name == 'package.json':
        return '前端构建配置，声明前端需要哪些依赖，以及 npm run dev 如何启动页面。'
    if name.endswith('.bat'):
        return 'Windows 一键启动脚本，用来启动后端、前端，并配合浏览器打开系统页面。'
    if name.endswith('.ps1'):
        return 'PowerShell 辅助脚本，用来等待前端页面可访问后自动打开浏览器。'
    if 'application.yaml' in rel:
        return '后端主配置文件，配置数据库地址、端口、MyBatis、Redis 等运行参数。'
    if 'schema.sql' in rel:
        return '数据库建表脚本，用来创建 MES 系统需要的员工、设备、物料、工单、生产、质检、入库等表。'
    if 'alter-login.sql' in rel:
        return '旧表升级脚本，用来给已有员工表补充登录字段和测试账号。'
    if '/controller/' in path:
        return '接口入口文件，负责接收前端请求，把请求交给 Service 业务层处理。'
    if '/service/impl/' in path:
        return '业务实现文件，负责真正执行业务规则，例如登录校验、开始生产、质检、入库。'
    if '/service/' in path:
        return '业务接口文件，定义该模块对外提供哪些业务能力。'
    if '/mapper/' in path:
        return '数据访问文件，负责把 Java 操作转换成 SQL，对数据库进行增删改查。'
    if '/entity/' in path:
        return '实体类文件，对应数据库表中的一行数据。'
    if '/dto/' in path:
        return '数据传输类文件，用来接收前端提交的数据或返回页面需要的数据。'
    if '/security/' in path:
        return '权限控制文件，用来判断登录用户是否能访问某个接口。'
    if '/config/' in path:
        return '后端配置类文件，用来配置跨域、Swagger、拦截器、Redis 等基础能力。'
    if path.startswith('frontend/src/api/'):
        return '前端接口封装文件，用来统一调用后端对应模块接口。'
    if path.startswith('frontend/src/views/'):
        return '前端页面文件，负责显示具体业务页面并调用接口完成操作。'
    if path.startswith('frontend/src/router/'):
        return '前端路由文件，决定登录后点击菜单时显示哪个页面。'
    if path.startswith('frontend/src/layout/'):
        return '前端整体布局文件，负责顶部、侧边栏和主内容区域。'
    if path.startswith('frontend/src/store/'):
        return '前端登录状态文件，保存 token、用户信息和角色。'
    return '项目核心文件，参与系统运行或页面展示。'


def relation_for(rel):
    path = rel.replace('\\', '/')
    if '/controller/' in path:
        base = Path(rel).stem.replace('Controller', '')
        return f'前端页面或 api 文件调用本 Controller；Controller 再调用 {base}Service；Service 再通过 Mapper 访问数据库。'
    if '/service/impl/' in path:
        base = Path(rel).stem.replace('ServiceImpl', '')
        return f'实现 {base}Service 接口，通常被 Controller 调用，并通过 {base}Mapper 或其他 Mapper 操作数据库。'
    if '/mapper/' in path:
        return '被 Service 层调用，直接对应数据库表的查询、新增、修改和删除。'
    if '/entity/' in path:
        return '被 Mapper、Service、Controller 共同使用，用来承载数据库记录。'
    if '/dto/' in path:
        return '被 Controller 接收请求参数，或被 Service 组装后返回给前端。'
    if path.startswith('frontend/src/api/'):
        return '被前端页面调用；内部通过 request.js 自动携带 token，请求后端 Controller 接口。'
    if path.startswith('frontend/src/views/'):
        return '通过 api 文件调用后端接口；页面操作会影响数据库中的工单、生产、质检或入库记录。'
    if path == 'frontend/src/api/request.js':
        return '所有前端 api 文件都依赖它，它统一设置后端地址、请求头和错误处理。'
    if path == '启动项目.bat' or path == 'START_ALL.bat':
        return '调用 mvnw.cmd 启动后端，调用 npm run dev 启动前端，再调用 OPEN_FRONTEND.ps1 打开浏览器。'
    if path == 'OPEN_FRONTEND.ps1':
        return '被启动脚本调用，检测前端页面是否准备好，准备好后打开浏览器。'
    if path.endswith('schema.sql'):
        return '后端实体类、Mapper SQL 操作都依赖这些表结构。'
    return '与同模块其他文件配合完成系统运行。'


def business_for(rel):
    text = rel
    bits = []
    for k, v in BUSINESS_TERMS.items():
        if k.lower() in text.lower():
            bits.append(v)
    if bits:
        return ' '.join(bits)
    if 'login' in text.lower() or 'auth' in text.lower():
        return BUSINESS_TERMS['Auth']
    if 'storage' in text.lower():
        return BUSINESS_TERMS['Storage']
    return '该文件是系统运行链路的一部分，支撑吸尘器生产 MES 的登录、生产、质检、入库或数据展示。'


def simple_line_explain(line, ext):
    s = line.strip()
    if not s:
        return '空行，用来分隔代码，让文件更容易阅读。'
    if s.startswith('//') or s.startswith('#') or s.startswith('/*') or s.startswith('*'):
        return '注释，给人看的说明，不会直接执行业务逻辑。'
    if ext == '.java':
        if s.startswith('package '): return '声明这个 Java 文件属于哪个包，方便按模块管理代码。'
        if s.startswith('import '): return '引入其他类或工具，让当前文件可以使用它们。'
        if '@RestController' in s: return '说明这个类是后端接口入口，前端请求会进入这里。'
        if '@Service' in s: return '说明这个类是业务处理类，负责执行具体业务规则。'
        if '@Mapper' in s: return '说明这是 MyBatis 数据访问接口，用于操作数据库。'
        if '@GetMapping' in s: return '定义一个查询类接口，前端用 GET 请求访问。'
        if '@PostMapping' in s: return '定义一个提交类接口，前端用 POST 请求访问。'
        if '@PutMapping' in s: return '定义一个修改类接口，前端用 PUT 请求访问。'
        if '@DeleteMapping' in s: return '定义一个删除类接口，前端用 DELETE 请求访问。'
        if '@RequireRole' in s: return '声明访问该接口需要哪些角色权限。'
        if s.startswith('public class') or s.startswith('public record') or s.startswith('public enum') or s.startswith('public interface'):
            return '定义一个 Java 类型，是系统中的一个功能单元。'
        if 'private final' in s or 'private ' in s: return '定义成员变量，用来保存当前类需要使用的数据或依赖对象。'
        if 'return ' in s: return '返回处理结果，通常会返回给前端或上一层调用者。'
        if 'throw new' in s: return '主动抛出错误，表示当前业务条件不满足。'
        if 'if (' in s or s.startswith('if('): return '条件判断，只有满足条件时才执行里面的逻辑。'
        if 'for (' in s or s.startswith('for('): return '循环处理多条数据。'
        if s.startswith('@'): return '注解，用来告诉 Spring、MyBatis 或 Swagger 这段代码的特殊含义。'
        if 'select' in s.lower() or 'insert' in s.lower() or 'update' in s.lower() or 'delete' in s.lower(): return 'SQL 语句，用来查询或修改数据库。'
    if ext in ['.js', '.vue']:
        if s.startswith('import '): return '引入其他前端文件或组件，方便当前页面使用。'
        if s.startswith('export '): return '导出函数、对象或配置，供其他文件使用。'
        if 'axios' in s or 'request' in s: return '发起前后端请求，把页面操作传给后端。'
        if '<template' in s: return 'Vue 页面模板开始，描述页面上显示什么内容。'
        if '<script' in s: return 'Vue 脚本区域开始，编写页面逻辑。'
        if '<style' in s: return 'Vue 样式区域开始，控制页面外观。'
        if 'router' in s: return '和页面跳转有关，决定打开哪个功能页面。'
        if 'token' in s.lower(): return '和登录凭证有关，用于证明用户已经登录。'
        if 'role' in s.lower(): return '和用户角色有关，用于控制显示哪些菜单。'
        if 'function' in s or '=>' in s: return '定义一个前端函数，用来处理按钮点击、请求接口或页面数据。'
        if s.startswith('<'): return '页面标签，用来显示按钮、表格、表单或布局。'
    if ext == '.sql':
        if s.lower().startswith('create table'): return '创建数据库表，用来保存某类业务数据。'
        if s.lower().startswith('drop table'): return '删除旧表，方便重新建表。'
        if s.lower().startswith('insert'): return '插入初始数据，例如测试账号或基础资料。'
        if s.lower().startswith('alter table'): return '修改已有表结构，例如增加登录字段。'
        if 'primary key' in s.lower(): return '设置主键，保证每条记录都有唯一编号。'
        if 'foreign key' in s.lower(): return '设置表之间的关联关系。'
    if ext in ['.yaml', '.properties']:
        if ':' in s or '=' in s: return '配置项，告诉系统运行时使用哪个地址、端口或参数。'
    if ext in ['.bat', '.ps1']:
        if s.lower().startswith('start'): return '打开一个新窗口或启动一个程序。'
        if 'mvnw.cmd' in s: return '启动后端服务。'
        if 'npm run dev' in s: return '启动前端页面服务。'
        if 'Invoke-WebRequest' in s: return '检测前端页面是否已经可以访问。'
        if 'Start-Process' in s: return '打开浏览器访问系统页面。'
    return '这一行参与当前文件的具体逻辑，和上下文一起完成该模块功能。'


def explain_lines(code, ext, max_lines=160):
    lines = code.splitlines()
    result = []
    for i, line in enumerate(lines, start=1):
        if i > max_lines:
            result.append(('...', f'后续还有 {len(lines)-max_lines} 行，主要延续本文件前面的同类逻辑。'))
            break
        result.append((str(i), simple_line_explain(line, ext)))
    return result


def add_file_section(doc, rel):
    path = ROOT / rel
    ext = path.suffix
    try:
        code = path.read_text(encoding='utf-8')
    except UnicodeDecodeError:
        code = path.read_text(encoding='gbk', errors='replace')
    add_para(doc, rel, 'Heading 3')
    add_bullet(doc, '\u6240\u5c5e\u6a21\u5757\uff1a' + module_for(rel))
    add_bullet(doc, '\u6587\u4ef6\u4f5c\u7528\uff1a' + role_for(rel))
    add_bullet(doc, '\u4e0e\u5176\u4ed6\u6587\u4ef6\u7684\u5173\u7cfb\uff1a' + relation_for(rel))
    add_bullet(doc, '\u4e1a\u52a1\u610f\u4e49\uff1a' + business_for(rel))
    add_para(doc, '\u5b8c\u6574\u4ee3\u7801\u53ca\u9010\u884c\u89e3\u91ca\uff1a', bold=True)
    add_para(doc, '\u8bf4\u660e\uff1a\u4e0b\u9762\u6309\u7167\u201c\u4ee3\u7801/\u5185\u5bb9\u884c + \u5bf9\u5e94\u89e3\u91ca\u201d\u7684\u65b9\u5f0f\u6392\u5217\u3002\u6bcf\u4e00\u884c\u4ee3\u7801\u540e\u9762\u90fd\u7d27\u8ddf\u4e00\u884c\u89e3\u91ca\uff0c\u4fbf\u4e8e\u7b54\u8fa9\u65f6\u6309\u884c\u8bf4\u660e\u542b\u4e49\u3002')
    add_code_with_inline_explanations(doc, code, ext)


def build():
    files = collect_files()
    doc = Document()
    setup_doc(doc)
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run('吸尘器生产 MES 系统源码讲解文档')
    set_font(r, size=21, bold=True)
    add_para(doc, '本文档按项目结构整理当前 MES 项目的核心代码文件。每个文件均包含文件作用、所属模块、关联关系、完整代码和通俗解释；其中涉及代码、配置、命令或脚本内容的部分，统一整理为“代码/内容行 + 对应解释”的格式，便于没有编程基础的读者逐句理解。')
    add_para(doc, '说明：package-lock.json、node_modules、dist、target、已有说明文档等自动生成或非核心讲解文件未纳入正文，以免影响阅读。')

    add_para(doc, '一、项目整体制作思路', 'Heading 1')
    for text in [
        '本项目采用前后端分离结构。前端负责显示页面和收集用户操作，后端负责处理业务规则和保存数据。',
        '管理员先维护员工、设备、物料、工序和工单；操作工按工单生产报工；质检员登记合格或不合格；仓管员只把质检合格产品入库。',
        '前端通过 request.js 统一调用后端接口，登录成功后保存 token，后续请求自动携带 token。',
        '后端通过 Controller 接收请求，Service 执行业务规则，Mapper 操作数据库，Entity 对应数据库表。',
        '启动项目.bat 会启动后端 Spring Boot、前端 Vite，并调用 OPEN_FRONTEND.ps1 在前端可访问后自动打开浏览器。',
    ]:
        add_bullet(doc, text)

    add_para(doc, '二、核心数据流转', 'Heading 1')
    flow_rows = [
        ['环节', '操作人员', '系统记录', '下一步影响'],
        ['创建工单', '管理员', 'mes_work_order', '操作工根据工单生产'],
        ['生产报工', '操作工', 'mes_produce_record', '质检员可以查看待检产品'],
        ['质量检查', '质检员', 'mes_quality_check', '合格产品允许入库，不合格产品拦截'],
        ['成品入库', '仓管员', 'mes_product_storage', '库存和入库历史更新'],
        ['数据看板', '管理员', '汇总多张表', '查看生产、质检、库存整体情况'],
    ]
    add_table(doc, flow_rows)

    current = None
    for rel in files:
        module = module_for(rel)
        if module != current:
            current = module
            add_para(doc, current, 'Heading 1')
        add_file_section(doc, rel)

    doc.core_properties.author = 'MES Project'
    doc.core_properties.title = '吸尘器生产 MES 系统源码讲解文档'
    doc.save(OUT)
    print(str(OUT))
    print('files', len(files))
    print('paragraphs', len(doc.paragraphs), 'tables', len(doc.tables))

if __name__ == '__main__':
    build()
